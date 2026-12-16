package com.crowwire.ui.projects

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.ui.components.GridBackground
import com.crowwire.ui.theme.CrowWireColors

@Composable
fun ProjectsScreen(
    onNewProject: () -> Unit,
    onOpenProject: (String) -> Unit,
    viewModel: ProjectsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ProjectEntity?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewProject,
                containerColor = CrowWireColors.Cyan500,
                contentColor = CrowWireColors.Navy950
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = "مشروع جديد")
                    Spacer(Modifier.width(6.dp))
                    Text("مشروع جديد", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { padding ->
        GridBackground {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Hub, null, tint = CrowWireColors.Cyan400, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("CrowWire", style = MaterialTheme.typography.headlineMedium)
                        Text("UI Architecture Studio v2", style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextMuted)
                    }
                }
                Spacer(Modifier.height(22.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("ابحث عن مشروع...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CrowWireColors.Navy950,
                        unfocusedContainerColor = CrowWireColors.Navy950,
                        focusedBorderColor = CrowWireColors.Cyan400,
                        unfocusedBorderColor = CrowWireColors.Navy700
                    )
                )
                Spacer(Modifier.height(16.dp))
                if (!state.isLoading && state.projects.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            if (state.query.isBlank()) "لا توجد مشاريع بعد. أنشئ أول مشروع." else "لا توجد نتائج مطابقة.",
                            color = CrowWireColors.TextSecondary
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
                        items(state.projects, key = { it.id }) { project ->
                            ProjectCard(
                                project = project,
                                onClick = { onOpenProject(project.id) },
                                onDuplicate = { viewModel.duplicateProject(project.id) {} },
                                onDelete = { pendingDelete = project }
                            )
                        }
                        item { Spacer(Modifier.height(90.dp)) }
                    }
                }
            }
        }
    }

    pendingDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف المشروع") },
            text = { Text("سيتم حذف «${project.name}» وكل شاشاته نهائياً.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteProject(project.id); pendingDelete = null }) { Text("حذف", color = CrowWireColors.Red500) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ProjectCard(
    project: ProjectEntity,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CrowWireColors.Navy850, RoundedCornerShape(14.dp))
            .border(1.dp, CrowWireColors.Navy700, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiniWireframe(Modifier.weight(1f))
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "خيارات المشروع") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("نسخ المشروع") }, onClick = { menu = false; onDuplicate() })
                    DropdownMenuItem(text = { Text("حذف") }, onClick = { menu = false; onDelete() })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(project.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (project.description.isNotBlank()) {
            Text(project.description, style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag(project.category)
            Tag(project.connectivity)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${project.techStack} • ${DateUtils.getRelativeTimeSpanString(project.lastEdited)}",
            style = MaterialTheme.typography.labelSmall,
            color = CrowWireColors.TextMuted
        )
    }
}

@Composable
private fun MiniWireframe(modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { index ->
            Box(
                Modifier
                    .size(if (index == 1) 42.dp else 32.dp)
                    .background(CrowWireColors.Navy950, RoundedCornerShape(7.dp))
                    .border(1.dp, if (index == 1) CrowWireColors.Cyan400 else CrowWireColors.Navy700, RoundedCornerShape(7.dp))
            )
        }
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = CrowWireColors.Cyan400,
        modifier = Modifier
            .background(CrowWireColors.Cyan500.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
