package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyNote
import com.example.data.model.NoteCategory
import com.example.data.model.NoteMood

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorSheet(
    editingNote: DailyNote?,
    defaultDateKey: String,
    defaultHijriLabel: String,
    isSaving: Boolean,
    onSave: (
        noteId: String?,
        title: String,
        content: String,
        dateKey: String,
        hijriLabel: String,
        category: NoteCategory,
        mood: NoteMood,
        pinned: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(editingNote) { mutableStateOf(editingNote?.title ?: "") }
    var content by remember(editingNote) { mutableStateOf(editingNote?.content ?: "") }
    var category by remember(editingNote) {
        mutableStateOf(editingNote?.let { NoteCategory.fromRaw(it.category) } ?: NoteCategory.REFLEKSI)
    }
    var mood by remember(editingNote) {
        mutableStateOf(editingNote?.let { NoteMood.fromRaw(it.mood) } ?: NoteMood.TENANG)
    }
    var pinned by remember(editingNote) { mutableStateOf(editingNote?.pinned ?: false) }

    val dateKey = editingNote?.dateKey?.takeIf { it.isNotBlank() } ?: defaultDateKey
    val hijriLabel = editingNote?.hijriDateLabel?.takeIf { it.isNotBlank() } ?: defaultHijriLabel
    val canSave = title.trim().isNotEmpty() && content.trim().isNotEmpty() && !isSaving

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (editingNote == null) "Catatan Harian Baru" else "Sunting Catatan Harian",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "$dateKey • $hijriLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Judul catatan") },
                placeholder = { Text("Contoh: Muhasabah setelah Subuh") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Suasana Hati",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteMood.entries.forEach { item ->
                    FilterChip(
                        selected = mood == item,
                        onClick = { mood = item },
                        label = { Text(item.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { if (it.length <= 5000) content = it },
                label = { Text("Isi refleksi / doa / target hari ini") },
                placeholder = { Text("Tuliskan rasa syukur, doa khusus, atau evaluasi ibadah hari ini...") },
                minLines = 5,
                maxLines = 9,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_content_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sematkan di bagian atas",
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = pinned,
                    onCheckedChange = { pinned = it }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !isSaving
                ) {
                    Text("Batal")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            editingNote?.id,
                            title,
                            content,
                            dateKey,
                            hijriLabel,
                            category,
                            mood,
                            pinned
                        )
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_note_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (editingNote == null) "Simpan Catatan" else "Perbarui")
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
