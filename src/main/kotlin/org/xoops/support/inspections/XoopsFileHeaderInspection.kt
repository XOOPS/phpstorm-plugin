package org.xoops.support.inspections

import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.jetbrains.php.lang.documentation.phpdoc.psi.PhpDocComment
import com.jetbrains.php.lang.psi.PhpFile
import com.jetbrains.php.lang.psi.visitors.PhpElementVisitor
import org.xoops.support.fix.Edits
import org.xoops.support.fix.XoopsFix
import org.xoops.support.psi.Php
import org.xoops.support.psi.XoopsPaths

/**
 * Module PHP files open with a docblock carrying `@license`. Every comment in the first
 * 4000 characters is read from the PSI — XOOPS files often carry the licence in the second
 * docblock, after the "You may not change or alter" banner — and any mention of a licence
 * or a copyright ends the check: a tag is never written over somebody else's provenance.
 * Ordinary comments stay in place. The fix is offered only outside
 * third-party and test trees, and only on the host file: a `"<?php …"` string literal inside
 * the code is an injected fragment, never a file.
 */
class XoopsFileHeaderInspection : XoopsInspection() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PhpElementVisitor() {
            override fun visitFile(file: PsiFile) {
                val php = file as? PhpFile ?: return
                if (skipConvention(php) || XoopsPaths.isLanguageFile(php)) return
                val path = XoopsPaths.path(php)
                if (path.endsWith("/xoops_version.php")) return
                if (listOf("/modules/", "/class/", "/kernel/", "/include/").none { path.contains(it) }) return
                if (!php.text.removePrefix("﻿").startsWith("<?php")) return
                val statements = Php.executableTopLevel(php)
                if (statements.isNotEmpty() && RootPathGuardPolicy.is404Stub(statements)) return

                if (hasCredits(php)) return
                val fixes = mutableListOf(AddFileHeaderFix())
                if (canAddStrict(php)) fixes.add(AddFileHeaderFix(strict = true))
                holder.registerProblem(
                    php.firstChild ?: php,
                    "XOOPS: file has no header docblock with @copyright / @license",
                    ProblemHighlightType.WEAK_WARNING, *fixes.toTypedArray(),
                )
            }
        }
    }

    companion object {
        private const val HEAD = 4000
        private val provenance = Regex("(?i)licen[cs]e|@author|copyright|\u00a9|\\(c\\)\\s*\\d|\\b(?:GPL|AGPL|LGPL|MIT|BSD|Apache)\\b")

        fun hasCredits(file: PhpFile) = headComments(file).any(provenance::containsMatchIn)

        fun canAddStrict(file: PhpFile) = file.virtualFile?.bom == null && file.text.startsWith("<?php") &&
            !Regex("""(?i)\bstrict_types\b""").containsMatchIn(file.text)

        /** Text of every comment that starts within the first [HEAD] characters. */
        private fun headComments(file: PhpFile): List<String> =
            (PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java) + PsiTreeUtil.collectElementsOfType(file, PhpDocComment::class.java))
                .filter { it.textRange.startOffset < HEAD }
                .map { it.text }
    }
}

class AddFileHeaderFix(private val strict: Boolean = false) : XoopsFix() {
    override fun getFamilyName(): String =
        if (strict) "Add strict_types=1 and XOOPS file header" else "Add XOOPS file header docblock"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val file = descriptor.psiElement?.containingFile as? PhpFile ?: return
        if (Php.isInjected(file) || XoopsFileHeaderInspection.hasCredits(file)) return
        if (strict && !XoopsFileHeaderInspection.canAddStrict(file)) return
        val text = file.text
        val opening = Regex("""^\uFEFF?<\?php(?:\s+declare\s*\(\s*strict_types\s*=\s*[01]\s*\)\s*;)?""",
            RegexOption.IGNORE_CASE).find(text) ?: return
        val offset = opening.value.length
        val declaration = if (strict) "\n\ndeclare(strict_types=1);" else ""
        val separator = if (text.getOrNull(offset) == '\n') "" else "\n"
        Edits.insertAt(project, file, offset, "$declaration\n\n$HEADER$separator")
    }

    companion object {
        val HEADER = """
            |/*
            | * You may not change or alter any portion of this comment or credits
            | * of supporting developers from this source code or any supporting source code
            | * which is considered copyrighted (c) material of the original comment or credit authors.
            | *
            | * This program is distributed in the hope that it will be useful,
            | * but WITHOUT ANY WARRANTY; without even the implied warranty of
            | * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
            | */
            |
            |/**
            | * @copyright    XOOPS Project (https://xoops.org)
            | * @license      GNU GPL 2.0 or later (https://www.gnu.org/licenses/gpl-2.0.html)
            | * @author       XOOPS Development Team
            | */
        """.trimMargin()
    }
}
