package org.xoops.support.inspections

import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import com.intellij.psi.util.PsiTreeUtil
import com.jetbrains.php.lang.psi.PhpFile
import com.jetbrains.php.lang.psi.elements.AssignmentExpression
import com.jetbrains.php.lang.psi.elements.ClassReference
import com.jetbrains.php.lang.psi.elements.Include
import com.jetbrains.php.lang.psi.elements.MethodReference
import com.jetbrains.php.lang.psi.elements.NewExpression
import com.jetbrains.php.lang.psi.elements.Variable
import org.xoops.support.fix.XoopsFix
import org.xoops.support.psi.Php
import org.xoops.support.psi.XoopsCore
import org.xoops.support.psi.XoopsPaths

/** A table-backed tree can be replaced only if its sole use is an ordered dropdown. */
internal class ObjectTreeSelectFix : XoopsFix() {
    override fun getFamilyName() = "Build the dropdown with XoopsObjectTree"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val ref = descriptor.psiElement as? ClassReference ?: return
        val (loader, init, call, code) = conversion(ref) ?: return
        val manager = PsiDocumentManager.getInstance(project)
        val doc = manager.getDocument(ref.containingFile) ?: return
        // Edit from bottom to top and commit the three dependent changes together.
        doc.replaceString(call.textRange.startOffset, call.textRange.endOffset, code)
        val start = init.textRange.startOffset
        val line = doc.getLineStartOffset(doc.getLineNumber(start))
        doc.deleteString(if (doc.charsSequence.subSequence(line, start).isBlank()) line else start, init.textRange.endOffset)
        doc.replaceString(loader.textRange.startOffset, loader.textRange.endOffset, "require_once XOOPS_ROOT_PATH . '/class/tree.php'")
        manager.commitDocument(doc)
    }

    data class Conversion(val loader: Include, val init: PsiElement, val call: PsiElement, val code: String)

    companion object {
        private val loaderPath = Regex("""XOOPS_ROOT_PATH\s*\.\s*(['"])/class/xoopstree\.php\1""")
        private val constructor = Regex("""new\s+\\?XoopsTree\s*\(\s*([$]xoopsDB->prefix\(\s*['"](\w+)['"]\s*\))\s*,\s*['"](\w+)['"]\s*,\s*['"](\w+)['"]\s*\)""")
        private val dropdown = Regex("""->makeMySelBox\(\s*['"](\w+)['"]\s*,\s*['"]\1['"]\s*,\s*([$]\w+|\d+)\s*(?:,\s*([01])\s*)?\)""")
        private val locals = setOf("treeResult", "treeNodes", "treeRow", "treeNode")

        private fun integerKeys(file: PhpFile, table: String, id: String, parent: String): Boolean {
            val root = XoopsPaths.moduleRoot(file.virtualFile) ?: return false
            val schema = root.findFileByRelativePath("sql/${InstallSql.MODULE_SCHEMA}") ?: return false
            val schemaFile = PsiManager.getInstance(file.project).findFile(schema) ?: return false
            if (!InstallSql.installerFile(schemaFile)) return false
            val ddl = InstallSql.stripComments(schemaFile.text).split(';').singleOrNull {
                InstallSql.createTable.find(it)?.groupValues?.get(1) == table
            } ?: return false
            return listOf(id, parent).all { key ->
                Regex("""(?i)[(,]\s*`?$key`?\s+(?:tinyint|smallint|mediumint|int|integer|bigint)\b""").containsMatchIn(ddl)
            }
        }

        fun conversion(ref: ClassReference): Conversion? {
            val file = ref.containingFile as? PhpFile ?: return null
            if (ref.fqn != "\\XoopsTree" || !XoopsCore.atLeast(file, XoopsCore.Version(2, 5, 12))) return null
            val new = ref.parent as? NewExpression ?: return null
            val (table, tableName, id, parent) = constructor.matchEntire(new.text)?.destructured ?: return null
            val assignment = new.parent as? AssignmentExpression ?: return null
            val tree = assignment.variable as? Variable ?: return null
            val init = Php.statementInBlock(new) ?: return null
            // A top-level variable may still be used by other scripts after this file returns.
            val scope = Php.enclosingFunction(init) ?: return null
            if (init.parent.parent != scope || init.text != "${assignment.text};" ||
                !Regex("""[$]\w+\s*=\s*""").matches(assignment.text.removeSuffix(new.text))) return null
            val loader = PsiTreeUtil.findChildrenOfType(scope, Include::class.java).singleOrNull()?.takeIf {
                loaderPath.matches(it.argument?.text.orEmpty())
            } ?: return null
            val loadStatement = Php.statementInBlock(loader) ?: return null
            if (loadStatement.parent != init.parent || loadStatement.text != "${loader.text};" ||
                loader.textOffset >= init.textOffset || file.text.contains("/class/tree.php")) return null
            if (PsiTreeUtil.findChildrenOfType(file, ClassReference::class.java).count { it.name == "XoopsTree" } != 1) return null
            val variables = PsiTreeUtil.findChildrenOfType(scope, Variable::class.java)
            if (variables.any { it.name in locals }) return null
            val use = variables.singleOrNull { it.name == tree.name && it != tree } ?: return null
            val call = use.parent as? MethodReference ?: return null
            if (call.classReference != use || Php.enclosingFunction(call) != scope || use.textOffset <= init.textOffset) return null
            val statement = Php.statementInBlock(call) ?: return null
            if (statement.text != "${call.text};") return null
            val (title, selected, none) = dropdown.matchEntire(call.text.removePrefix(tree.text))?.destructured ?: return null
            if (setOf(id, parent, title).size != 3) return null
            if (!integerKeys(file, tableName, id, parent)) return null
            val code = """
                |${'$'}treeResult = ${'$'}xoopsDB->query('SELECT `$id`, `$parent`, `$title` FROM ' . $table . ' ORDER BY `$title`');
                |if (!${'$'}xoopsDB->isResultSet(${'$'}treeResult)) {
                |    throw new \RuntimeException('Cannot load tree options');
                |}
                |${'$'}treeNodes = [];
                |while (false !== (${'$'}treeRow = ${'$'}xoopsDB->fetchArray(${'$'}treeResult))) {
                |    ${'$'}treeNode = new \XoopsObject();
                |    ${'$'}treeNode->initVar('$id', XOBJ_DTYPE_INT, ${'$'}treeRow['$id']);
                |    ${'$'}treeNode->initVar('$parent', XOBJ_DTYPE_INT, ${'$'}treeRow['$parent']);
                |    ${'$'}treeNode->initVar('$title', XOBJ_DTYPE_TXTBOX, ${'$'}treeRow['$title']);
                |    ${'$'}treeNodes[] = ${'$'}treeNode;
                |}
                |${tree.text} = new \XoopsObjectTree(${'$'}treeNodes, '$id', '$parent');
                |echo ${tree.text}->makeSelectElement('$id', '$title', '--', $selected, ${none == "1"})->render();
            """.trimMargin().replace("\n", "\n" + Php.lineIndent(statement))
            return Conversion(loader, init, statement, code)
        }
    }
}
