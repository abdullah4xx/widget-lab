package com.widget.lab.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.widget.lab.data.ImportedWidget
import com.widget.lab.engine.GithubContributionsParser
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianDialog
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianTextField
import com.widget.lab.ui.design.typography.ObsidianTypography

@Composable
fun GithubAccountDialog(
    state: MainUiState,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    var userDraft by remember(state.settings.githubUser) { mutableStateOf(state.settings.githubUser) }
    val isValid = GithubContributionsParser.isValidUsername(userDraft)

    ObsidianDialog(
        title = "حساب GitHub للبيانات الحية",
        onDismissRequest = onDismiss,
        confirmText = "حفظ وجلب الآن",
        confirmEnabled = isValid && !state.isFetchingGithub,
        onConfirm = {
            onSubmit(userDraft)
            onDismiss()
        },
    ) {
        Text(
            text = "أدخل اسم المستخدم العام فقط لجلب سجل المساهمات بدون أي توكن أو كلمة مرور.",
            style = ObsidianTypography.caption,
            color = ObsidianColors.SecondaryText,
        )
        ObsidianTextField(
            value = userDraft,
            onValueChange = { userDraft = it.trim() },
            label = "اسم المستخدم",
            placeholder = "torvalds",
            isError = userDraft.isNotBlank() && !isValid,
            supportingText = if (userDraft.isNotBlank() && !isValid) {
                "يُسمح بالحروف الإنجليزية والأرقام والشرطة المفردة فقط."
            } else null,
            monospace = true,
            modifier = Modifier.fillMaxWidth(),
        )
        state.githubData?.let { data ->
            ObsidianStatusBadge(
                text = "@${data.user} · ستريك ${data.streak.current} · إجمالي ${data.total}",
                tone = BadgeTone.SUCCESS,
                monospace = true,
            )
        }
    }
}

@Composable
fun RenameWidgetDialog(
    target: ImportedWidget,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember(target.id) { mutableStateOf(target.displayName) }

    ObsidianDialog(
        title = "إعادة تسمية الودجت",
        onDismissRequest = onDismiss,
        confirmText = "حفظ الاسم",
        confirmEnabled = text.isNotBlank(),
        onConfirm = {
            onConfirm(text)
            onDismiss()
        },
    ) {
        ObsidianTextField(
            value = text,
            onValueChange = { if (it.length <= 60) text = it },
            label = "الاسم الجديد",
            placeholder = "أدخل اسم الودجت",
            supportingText = "${text.length}/60",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun DeleteWidgetDialog(
    target: ImportedWidget,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    ObsidianDialog(
        title = "حذف الودجت؟",
        onDismissRequest = onDismiss,
        confirmText = "حذف نهائي",
        destructive = true,
        onConfirm = {
            onConfirm()
            onDismiss()
        },
    ) {
        Text(
            text = "سيتم حذف \"${target.displayName}\" وإلغاء ربطه من أي ودجت مثبّت على الشاشة الرئيسية.",
            style = ObsidianTypography.body,
            color = ObsidianColors.SecondaryText,
        )
    }
}
