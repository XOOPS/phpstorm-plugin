package org.xoops.support.inspections

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.jetbrains.php.lang.psi.elements.ConcatenationExpression
import com.jetbrains.php.lang.psi.elements.MethodReference
import com.jetbrains.php.lang.psi.elements.PhpEchoStatement
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression
import com.jetbrains.php.lang.psi.visitors.PhpElementVisitor

/** Opt-in: PHP escaping changes entity handling, and XML output needs self-closing tags. */
class XoopsHtmlOutputInspection : XoopsInspection() {
    private val simpleTag = Regex("""<(br|hr|wbr)\s*/>""", RegexOption.IGNORE_CASE)
    private val metaStart = Regex("""^['"]<meta\s+[^<>]*$""", RegexOption.IGNORE_CASE)
    private val metaEnd = Regex("""(?<=['"])\s+/(?=>)""")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor =
        object : PhpElementVisitor() {
            override fun visitPhpMethodReference(reference: MethodReference) {
                if (reference.name !in setOf("htmlSpecialChars", "makeTboxData4Show", "makeTboxData4Edit") ||
                    skipConvention(reference.containingFile)) return
                val arg = reference.singleSanitizerArgument() ?: return
                val charset = "\\defined('_CHARSET') ? \\_CHARSET : 'UTF-8'"
                val escaped = "\\htmlspecialchars((string) ($arg), \\ENT_QUOTES | \\ENT_SUBSTITUTE, $charset)"
                // XOOPS restores ampersands first, then protects non-breaking space entities.
                val replacement = "\\str_ireplace(['&amp;', '&nbsp;'], ['&', '&amp;nbsp;'], $escaped)"
                holder.registerProblem(reference, "XOOPS: replace \$myts->${reference.name}() with PHP escaping and XOOPS entity handling",
                    ProblemHighlightType.WEAK_WARNING, ReplaceTextFix(reference.text, replacement, family = "Use PHP htmlspecialchars()"))
            }

            override fun visitPhpStringLiteralExpression(literal: StringLiteralExpression) {
                if (!literal.text.contains("/>") || literal.isHeredoc || skipConvention(literal.containingFile)) return
                var output: PsiElement = literal
                while (output.parent is ConcatenationExpression) output = output.parent
                if (output.parent !is PhpEchoStatement) return
                // Only edit plain text interspersed with void tags, never nested markup or attributes.
                val standalone = output == literal && '<' !in simpleTag.replace(literal.text, "")
                var html = if (standalone) simpleTag.replace(literal.text, "<$1>") else literal.text
                // For concatenated meta tags only touch the quoted closing fragment.
                if (output is ConcatenationExpression && output.rightOperand == literal &&
                    metaStart.matches(output.leftOperand?.text.orEmpty()) && html.drop(1).startsWith("' />")) {
                    html = metaEnd.replaceFirst(html, "")
                }
                if (html != literal.text) {
                    holder.registerProblem(literal, "XOOPS: omit the self-closing slash in HTML output",
                        ProblemHighlightType.WEAK_WARNING, ReplaceTextFix(literal.text, html, family = "Remove HTML void tag slashes"))
                }
            }
        }
}
