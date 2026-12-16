package org.xoops.support.inspections

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.util.PsiTreeUtil
import com.jetbrains.php.lang.psi.elements.ArrayAccessExpression
import com.jetbrains.php.lang.psi.elements.AssignmentExpression
import com.jetbrains.php.lang.psi.elements.ConcatenationExpression
import com.jetbrains.php.lang.psi.elements.FunctionReference
import com.jetbrains.php.lang.psi.elements.Include
import com.jetbrains.php.lang.psi.elements.MethodReference
import com.jetbrains.php.lang.psi.elements.Statement
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression
import com.jetbrains.php.lang.psi.elements.Variable
import com.jetbrains.php.lang.psi.visitors.PhpElementVisitor
import org.xoops.support.psi.Php
import org.xoops.support.psi.XoopsPaths

class XoopsIncludeOnceHeaderInspection : XoopsInspection() {
    private val sibling = Regex("""(['"])(?:\./)?(header|footer)\.php\1""")
    private val rooted = Regex("""(?:XOOPS_ROOT_PATH|__DIR__)\s*\.\s*(['"])/(?:header|footer)\.php\1""")
    private val modulePath = Regex("""^XOOPS_ROOT_PATH\s*\.\s*(['"])/modules/([\w-]+)/([\w./-]+)\1""")
    private val parentPath = Regex("""^(['"])((?:\.\./)+)(?=[\w.-])""")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor = IncludeVisitor(holder)

    private inner class IncludeVisitor(private val holder: ProblemsHolder) : PhpElementVisitor() {
        override fun visitPhpInclude(include: Include) {
            if (skipConvention(include.containingFile)) return
            val keyword = include.firstChild ?: return
            val word = keyword.text
            val arg = Php.unwrap(include.argument) ?: return
            val module = localModulePath(arg)
            if (!standalone(include)) {
                if (module != null) report(arg, module)
                return
            }
            val local = sibling.matchEntire(arg.text)?.groupValues?.get(2)
            // A bare include may depend on include_path. Never invent a sibling.
            if (local != null && include.containingFile.virtualFile?.parent?.findChild("$local.php")?.isDirectory != false) return
            val path = when {
                local != null -> "__DIR__ . '/$local.php'"
                rooted.matches(arg.text) -> arg.text
                else -> module ?: anchor(arg)
            }
            if (path != null) {
                updatePath(include, arg, path, module != null)
                return
            }
            if (word != "include" && word != "require") return
            val literal = PsiTreeUtil.findChildrenOfType(include, StringLiteralExpression::class.java).lastOrNull() ?: return
            val name = literal.contents.replace('\\', '/').lowercase().substringAfterLast('/')
            if (name == "header.php" || name == "footer.php") report(keyword, "${word}_once")
        }

        private fun updatePath(include: Include, arg: PsiElement, path: String, module: Boolean) {
            val word = include.firstChild?.text ?: return
            val required = keywordFor(word, arg.text, path, module)
            val start = arg.textRange.startOffset - include.textRange.startOffset
            val space = if (start == word.length) " " else ""
            val updated = include.text.replaceRange(start, start + arg.textLength, path)
                .replaceRange(0, word.length, required + space)
            if (updated != include.text) report(include, updated)
        }

        override fun visitPhpFunctionCall(reference: FunctionReference) {
            if (reference is MethodReference || reference.name !in setOf("file_exists", "is_file")) return
            val arg = Php.unwrap(reference.parameters.singleOrNull()) ?: return
            if (skipConvention(reference.containingFile)) return
            val path = localModulePath(arg) ?: checkedParentPath(arg) ?: return
            report(arg, path)
        }

        private fun report(element: PsiElement, replacement: String) =
            holder.registerProblem(element, "XOOPS: use $replacement for module includes",
                ProblemHighlightType.WEAK_WARNING, ReplaceTextFix(element.text, replacement, family = "Modernize XOOPS include paths and file checks"))
    }

    private fun standalone(include: Include) =
        include.parent is Statement && include.parent.text.trimEnd(';', ' ', '\t') == include.text

    private fun checkedParentPath(arg: PsiElement): String? {
        val path = anchor(arg) ?: return null
        val includes = PsiTreeUtil.findChildrenOfType(arg.containingFile, Include::class.java)
        // A value-producing include keeps its original path, so its existence check must too.
        if (includes.any { !standalone(it) && Php.unwrap(it.argument)?.text == arg.text }) return null
        return path
    }

    private fun keywordFor(word: String, original: String, path: String, module: Boolean): String = when {
        rooted.matches(original) || sibling.matches(original.replaceFirst(parentPath, "$1")) -> "require_once"
        module || path.contains("/mainfile.php") || path.contains("/include/cp_header.php") ||
            path.contains("/language/") || path.contains("/include/functions.php") ->
            if (word.endsWith("_once", true)) "require_once" else "require"
        else -> word
    }

    /** A copied module can otherwise include files from the original installation. */
    private fun localModulePath(arg: PsiElement): String? {
        if (arg !is ConcatenationExpression) return null
        val match = modulePath.find(arg.text) ?: return null
        val (quote, module, path) = match.destructured
        if (".." in path || path.startsWith('/')) return null
        val file = arg.containingFile
        val root = XoopsPaths.moduleRoot(file.virtualFile) ?: return null
        val target = root.findFileByRelativePath(path.trimEnd('/')) ?: return null
        if (target.isDirectory != path.endsWith('/')) return null
        val manifest = ManifestTemplates.manifestOf(file) ?: return null
        val declared = PsiTreeUtil.findChildrenOfType(manifest, AssignmentExpression::class.java).singleOrNull {
            val access = it.variable as? ArrayAccessExpression
            (access?.value as? Variable)?.name == "modversion" &&
                (access.index?.value as? StringLiteralExpression)?.contents == "dirname"
        }?.value as? StringLiteralExpression ?: return null
        if (declared.contents != module) return null
        val relative = XoopsPaths.relativeToModule(file.virtualFile) ?: return null
        val directory = relative.substringBeforeLast('/', "")
        val sibling = directory.isNotEmpty() && path.startsWith("$directory/")
        val depth = if (sibling) 0 else relative.count { it == '/' }
        val local = if (sibling) path.removePrefix("$directory/") else path
        return "${baseDirectory(depth)} . $quote/$local$quote" + arg.text.drop(match.value.length)
    }

    private fun baseDirectory(depth: Int): String = when (depth) {
        0 -> "__DIR__"
        1 -> "dirname(__DIR__)"
        else -> "dirname(__DIR__, $depth)"
    }

    private fun anchor(arg: PsiElement): String? {
        if (arg !is StringLiteralExpression && arg !is ConcatenationExpression) return null
        val path = arg.text
        val prefix = parentPath.find(path) ?: return null
        val depth = prefix.groupValues[2].count { it == '/' }
        val base = baseDirectory(depth)
        return "$base . ${path.first()}/" + path.drop(prefix.value.length)
    }
}
