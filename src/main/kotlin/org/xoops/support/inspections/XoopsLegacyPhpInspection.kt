package org.xoops.support.inspections

import com.intellij.codeInspection.BatchQuickFix
import com.intellij.codeInspection.CommonProblemDescriptor
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.refactoring.rename.RenameProcessor
import com.jetbrains.php.lang.psi.elements.ArrayAccessExpression
import com.jetbrains.php.lang.psi.elements.AssignmentExpression
import com.jetbrains.php.lang.psi.elements.BinaryExpression
import com.jetbrains.php.lang.psi.elements.ClassReference
import com.jetbrains.php.lang.psi.elements.ConstantReference
import com.jetbrains.php.lang.psi.elements.FunctionReference
import com.jetbrains.php.lang.psi.elements.GroupStatement
import com.jetbrains.php.lang.psi.elements.Method
import com.jetbrains.php.lang.psi.elements.PhpEchoStatement
import com.jetbrains.php.lang.psi.elements.MethodReference
import com.jetbrains.php.lang.psi.elements.Statement
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression
import com.jetbrains.php.lang.psi.elements.Variable
import com.jetbrains.php.lang.psi.elements.While
import com.jetbrains.php.lang.psi.visitors.PhpElementVisitor
import org.xoops.support.fix.XoopsFix
import org.xoops.support.psi.Php
import org.xoops.support.psi.XoopsCore

/** Mechanical migrations for legacy module scripts. Match PHP expressions, never arbitrary source lines. */
class XoopsLegacyPhpInspection : XoopsInspection() {
    private val byReference = Regex("""^\$\w+\s*=\s*&\s*""")
    private val dbParam = Regex("""&?\s*[$]db(\s*=\s*null)?""", RegexOption.IGNORE_CASE)
    private val homepage = Regex("""http://www\.xoops\.org(?=/|[\s>'"]|$)""", RegexOption.IGNORE_CASE)

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor =
        object : PhpElementVisitor() {
            private fun suggest(element: PsiElement, message: String, replacement: String) {
                holder.registerProblem(element, "XOOPS: $message", ProblemHighlightType.WEAK_WARNING,
                    ReplaceTextFix(element.text, replacement))
            }

            override fun visitElement(element: PsiElement) {
                if (element.firstChild != null || !element.textMatches("<?") || element.parent !is GroupStatement) return
                if (PsiTreeUtil.skipWhitespacesForward(element) !is PhpEchoStatement || skipConvention(element.containingFile)) return
                suggest(element, "Use a full PHP opening tag so echo works with short_open_tag disabled", "<?php")
            }

            override fun visitPhpFunctionCall(reference: FunctionReference) {
                if (reference is MethodReference || !reference.fqn.equals("\\xoops_getHandler", true) ||
                    skipConvention(reference.containingFile)) return
                val name = reference.name ?: return
                if (!name.equals("xoops_getHandler", true)) return
                val assignment = PsiTreeUtil.getParentOfType(reference, AssignmentExpression::class.java)
                val byRef = assignment != null && removeReference(assignment, reference, "xoops_getHandler")
                if (!byRef && name != "xoops_getHandler") {
                    holder.registerProblem(reference, "XOOPS: use the core spelling xoops_getHandler()",
                        ProblemHighlightType.WEAK_WARNING, RenameCallFix(name, "xoops_getHandler"))
                }
                if (!byRef && assignment?.value != reference) return
                val variable = assignment.variable as? Variable ?: return
                val target = RenameHandlerFix.targetFor(variable) ?: return
                holder.registerProblem(variable, "XOOPS: rename ${variable.text} to $$target using PhpStorm refactoring",
                    ProblemHighlightType.WEAK_WARNING, RenameHandlerFix(variable.name, target))
            }

            override fun visitPhpMethodReference(reference: MethodReference) {
                if (!reference.name.equals("getInstance", true) || reference.parameters.isNotEmpty()) return
                val receiver = reference.classReference as? ClassReference ?: return
                if (!receiver.fqn.equals("\\MyTextSanitizer", true) || skipConvention(reference.containingFile)) return
                val assignment = PsiTreeUtil.getParentOfType(reference, AssignmentExpression::class.java) ?: return
                removeReference(assignment, reference)
            }

            // One edit so a batch rename cannot invalidate the enclosing reference assignment.
            private fun removeReference(assignment: AssignmentExpression, call: FunctionReference, spelling: String? = null): Boolean {
                val variable = assignment.variable as? Variable ?: return false
                val prefix = byReference.find(assignment.text)?.value ?: return false
                if (assignment.text != prefix + call.text) return false
                val value = if (spelling == null) call.text else call.text.replaceFirst(call.name ?: return false, spelling)
                suggest(assignment, "Assign the returned object without &", "${variable.text} = $value")
                return true
            }

            override fun visitPhpArrayAccessExpression(expression: ArrayAccessExpression) {
                if ((expression.value as? Variable)?.name != "xoopsConfig") return
                val key = expression.index?.value as? ConstantReference ?: return
                if (key.text != "sitename" || skipConvention(expression.containingFile) ||
                    PsiTreeUtil.getParentOfType(expression, StringLiteralExpression::class.java) != null || key.resolve() != null) return
                suggest(key, "Quote the XOOPS site name key to avoid an undefined constant on PHP 8", "'sitename'")
            }

            override fun visitPhpAssignmentExpression(assignmentExpression: AssignmentExpression) {
                val target = assignmentExpression.variable as? ArrayAccessExpression ?: return
                val variable = target.value as? Variable ?: return
                if (variable.name != "xoopsOption" || (target.index?.value as? StringLiteralExpression)?.contents != "template_main" ||
                    Php.enclosingFunction(target) != null || skipConvention(target.containingFile)) return
                suggest(variable, "Set the global template explicitly before loading the core header", "\$GLOBALS['xoopsOption']")
            }

            override fun visitPhpWhile(whileStatement: While) {
                val assignment = Php.unwrap(whileStatement.condition) as? AssignmentExpression ?: return
                val call = assignment.value as? MethodReference ?: return
                if (assignment.variable !is Variable || !call.name.equals("fetchArray", true) || call.parameters.size != 1 ||
                    skipConvention(call.containingFile) || !Php.isDatabaseCall(call)) return
                // Older mysqli wrappers may return null at EOF, which would make this loop infinite.
                val version = XoopsCore.version(call.containingFile) ?: return
                if (version < XoopsCore.Version(2, 5, 12)) return
                suggest(assignment, "Test fetchArray() explicitly for end of data", "false !== (${assignment.text})")
            }

            override fun visitPhpBinaryExpression(expression: BinaryExpression) {
                val op = expression.operation ?: return
                if (!op.text.equals("or", true) || expression.parent !is Statement ||
                    expression.parent.text.trimEnd(';', ' ', '\t') != expression.text) return
                val right = expression.rightOperand ?: return
                val errorHandler = right is MethodReference && right.name == "show" && right.classReference?.text == "\$eh"
                if (!errorHandler && !right.text.startsWith("exit(") && !right.text.startsWith("die(")) return
                val left = expression.leftOperand ?: return
                val call = (if (left is AssignmentExpression) left.value else left) as? MethodReference ?: return
                if (!Php.isCall(call, "query", "exec", "queryF") || skipConvention(call.containingFile) || !Php.isDatabaseCall(call)) return
                val offset = op.textRange.startOffset - expression.textRange.startOffset
                val updated = expression.text.replaceRange(offset, offset + op.textLength, "||")
                // || binds tighter than =. Keep the database result, not the Boolean.
                val replacement = if (left is AssignmentExpression) "(${left.text})" + updated.drop(left.textLength) else updated
                suggest(expression, "Use || for the database failure check", replacement)
            }

            override fun visitPhpMethod(method: Method) {
                if (method.name != "__construct" || skipConvention(method.containingFile)) return
                val param = method.parameters.singleOrNull() ?: return
                if (param.name != "db" || !dbParam.matches(param.text)) return
                val base = method.containingClass?.extendsList?.referenceElements?.singleOrNull()?.fqn
                if (base !in setOf("\\XoopsObjectHandler", "\\XoopsPersistableObjectHandler")) return
                val parent = Php.methodCalls(method, "__construct").singleOrNull() ?: return
                if (parent.classReference?.text != "parent" || parent.parameters.firstOrNull()?.text != "\$db") return
                val nullable = '=' in param.text
                if (nullable && base != "\\XoopsPersistableObjectHandler") return
                val typed = if (nullable) "?\\XoopsDatabase \$db = null" else "\\XoopsDatabase \$db"
                holder.registerProblem(param, "XOOPS: type the handler database parameter as $typed (review callers)",
                    ProblemHighlightType.WEAK_WARNING, ReplaceTextFix(param.text, typed, family = "Type the XOOPS handler database parameter"))
            }

            override fun visitComment(comment: PsiComment) = checkHomepage(comment)

            override fun visitPhpStringLiteralExpression(literal: StringLiteralExpression) = checkHomepage(literal)

            private fun checkHomepage(element: PsiElement) {
                if (homepage.containsMatchIn(element.text) && !skipConvention(element.containingFile)) {
                    suggest(element, "Use HTTPS for the XOOPS homepage", homepage.replace(element.text, "https://www.xoops.org"))
                }
            }
        }
}

private class RenameHandlerFix(private val old: String, private val target: String) : XoopsFix(), BatchQuickFix {
    override fun getFamilyName() = "Rename XOOPS handler variable"
    override fun getName() = "Rename $$old to $$target"
    override fun startInWriteAction() = false

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        rename(project, listOf(descriptor), null)
    }

    override fun applyFix(
        project: Project,
        descriptors: Array<out CommonProblemDescriptor>,
        ignoredElements: MutableList<PsiElement>,
        refreshViews: Runnable?,
    ) {
        rename(project, descriptors.filterIsInstance<ProblemDescriptor>(), refreshViews)
    }

    private fun rename(project: Project, descriptors: List<ProblemDescriptor>, refreshViews: Runnable?) {
        // Each result has its own target. Preview all selected renames together.
        val renames = linkedMapOf<Variable, String>()
        for (descriptor in descriptors) {
            val variable = descriptor.psiElement as? Variable ?: continue
            val fix = descriptor.fixes?.filterIsInstance<RenameHandlerFix>()?.singleOrNull() ?: continue
            if (variable.name != fix.old || targetFor(variable) != fix.target) continue
            renames[variable] = fix.target
        }
        val first = renames.entries.firstOrNull() ?: return
        val processor = RenameProcessor(project, first.key, first.value, false, false)
        for ((variable, name) in renames.entries.drop(1)) processor.addElement(variable, name)
        processor.setPreviewUsages(true)
        if (refreshViews != null) processor.setPrepareSuccessfulSwingThreadCallback(refreshViews)
        processor.run()
    }

    companion object {
        private val handlerName = Regex("""([a-z][a-z0-9]*(?:_[a-z0-9]+)*)_(?:handler|h)""", RegexOption.IGNORE_CASE)
        private val wordBreak = Regex("_([a-z0-9])", RegexOption.IGNORE_CASE)

        private fun normalized(name: String): String? {
            val prefix = handlerName.matchEntire(name)?.groupValues?.get(1) ?: return null
            return wordBreak.replace(prefix) { it.groupValues[1].uppercase() } + "Handler"
        }

        fun targetFor(variable: Variable): String? {
            val target = normalized(variable.name) ?: return null
            val scope = Php.enclosingFunction(variable) ?: variable.containingFile
            // Two legacy spellings in one selection must not collapse into the same variable.
            val conflict = PsiTreeUtil.findChildrenOfType(scope, Variable::class.java).any {
                it.name != variable.name && (it.name == target || normalized(it.name) == target)
            }
            return if (conflict) null else target
        }
    }
}
