package com.academymanager.shared.presentation.settings


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.academymanager.shared.util.text

private val CrimsonError = Color(0xFFDC2626)

private data class SkillItem(val id: String, val sport: String, val category: String, val name: String)

private data class SkillCategory(val name: String, val skills: List<SkillItem>)

@Composable
fun SkillManagementScreen(onBack: () -> Unit) {
    val skills = remember { mutableStateListOf<SkillItem>() }
    // Categories exist on the server only through their skills, so a new one waits here for its first skill.
    val newCategories = remember { mutableStateListOf<Pair<String, String>>() }
    var selectedSport by remember { mutableStateOf("Cricket") }
    var newCategoryName by remember { mutableStateOf("") }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val operationsRepository: OperationsRepository = koinInject()

    val sports = (listOf("Cricket", "Badminton", "Football") + skills.map { it.sport }).distinctBy { it.lowercase() }
    val sportSkills = skills.filter { it.sport.equals(selectedSport, ignoreCase = true) }
    val currentCategories = sportSkills.groupBy { it.category }.map { SkillCategory(it.key, it.value) } +
        newCategories.filter { (sport, name) -> sport == selectedSport && sportSkills.none { it.category == name } }
            .map { SkillCategory(it.second, emptyList()) }
    val totalSkills = sportSkills.size

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "skill-categories")
            .onSuccess { cats ->
                newCategories.clear()
                cats.forEach { cat ->
                    val sport = cat.text("sport").ifBlank { "Cricket" }
                    val name = cat.text("name")
                    if (name.isNotBlank()) newCategories.add(sport to name)
                }
            }
        operationsRepository.getCollectionItems("default_academy", "skills")
            .onSuccess { items ->
                skills.clear()
                skills.addAll(
                    items.map {
                        SkillItem(it.text("id"), it.text("sport").ifBlank { "Cricket" }, it.text("category").ifBlank { "General" }, it.text("name"))
                    }
                )
            }
            .onFailure { snackbarHostState.showSnackbar(it.message ?: "Couldn't load skills") }
    }

    fun delete(items: List<SkillItem>) {
        scope.launch {
            for (skill in items) {
                val failure = operationsRepository.deleteCollectionItem("default_academy", "skills", skill.id).exceptionOrNull()
                if (failure != null) {
                    snackbarHostState.showSnackbar(failure.message ?: "${skill.name} wasn't deleted")
                    return@launch
                }
                skills.remove(skill)
            }
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue))
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Skill Management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Manage assessment skills per sport", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sports.forEach { sport ->
                            val selected = selectedSport == sport
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.88f))
                                    .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                    .clickable { selectedSport = sport }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(AcademySportIcon(sport), fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(sport, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                            }
                        }
                    }
                    Text(
                        text = "${currentCategories.size} categories · $totalSkills skills",
                        fontSize = 12.sp,
                        color = GlassPalette.DarkMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(currentCategories, key = { "${selectedSport}_${it.name}" }) { cat ->
                        var addSkillInput by remember(selectedSport, cat.name) { mutableStateOf("") }
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(GlassPalette.IceBlue)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("${cat.skills.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                        }
                                        IconButton(
                                            onClick = {
                                                newCategories.remove(selectedSport to cat.name)
                                                delete(cat.skills)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, "Delete Category", tint = CrimsonError, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                cat.skills.forEachIndexed { idx, skill ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("•  ${skill.name}", fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        IconButton(
                                            onClick = { delete(listOf(skill)) },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(Icons.Default.Close, "Remove", tint = GlassPalette.MutedSlate, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    if (idx < cat.skills.lastIndex) {
                                        HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.5f))
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = addSkillInput,
                                        onValueChange = { addSkillInput = it },
                                        placeholder = { Text("Add skill...", fontSize = 12.sp) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = glassTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (addSkillInput.isNotBlank()) {
                                                val skillName = addSkillInput.trim()
                                                val sport = selectedSport
                                                scope.launch {
                                                    operationsRepository.addCollectionItem(
                                                        "default_academy",
                                                        "skills",
                                                        mapOf(
                                                            "sport" to sport,
                                                            "category" to cat.name,
                                                            "name" to skillName,
                                                            "maxRating" to 5
                                                        )
                                                    ).onSuccess { id ->
                                                        skills.add(SkillItem(id, sport, cat.name, skillName))
                                                        addSkillInput = ""
                                                    }.onFailure {
                                                        snackbarHostState.showSnackbar(it.message ?: "Skill not added")
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.ElectricBlue)
                                    ) {
                                        Icon(Icons.Default.Add, "Add Skill", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newCategoryName,
                                    onValueChange = { newCategoryName = it },
                                    placeholder = { Text("New category name (e.g. Fitness)", fontSize = 12.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val catName = newCategoryName.trim()
                                        if (catName.isNotBlank()) {
                                            newCategoryName = ""
                                            scope.launch {
                                                operationsRepository.addCollectionItem(
                                                    "default_academy",
                                                    "skill-categories",
                                                    mapOf("sport" to selectedSport, "name" to catName)
                                                ).onSuccess {
                                                    if (newCategories.none { it.first.equals(selectedSport, ignoreCase = true) && it.second.equals(catName, ignoreCase = true) }) {
                                                        newCategories.add(selectedSport to catName)
                                                    }
                                                }.onFailure {
                                                    snackbarHostState.showSnackbar(it.message ?: "Category not added")
                                                }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                                ) {
                                    Text("Add", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
