package com.jeff.eduguide.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.window.Dialog
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import com.jeff.eduguide.components.*
import com.jeff.eduguide.models.TierType
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.user.UserViewModel
import com.jeff.eduguide.utils.Result

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgrammeDetailScreen(
    programmeId: String,
    onBack: () -> Unit,
    onOpenAiGuide: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    programmeViewModel: ProgrammeViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    LaunchedEffect(programmeId) {
        programmeViewModel.loadProgrammeDetail(programmeId)
    }

    val selectedProgramme by programmeViewModel.selectedProgramme.collectAsState()
    val bookmarkedIds by userViewModel.bookmarkedProgrammeIds.collectAsState()
    val courseListIds by userViewModel.courseListIds.collectAsState()
    val isBookmarked = bookmarkedIds.contains(programmeId)
    val isInCourseList = courseListIds.contains(programmeId)
    val context = LocalContext.current

    val programme = (selectedProgramme as? Result.Success)?.data

    when {
        selectedProgramme is Result.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = (selectedProgramme as Result.Error).message,
                    fontFamily = PlusJakartaSans,
                    color = SoftBlack
                )
            }
            return
        }
        programme == null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DeepGreen)
            }
            return
        }
    }
    
    val p = programme
    val careerTitles by produceState(initialValue = p.careerPaths.ifEmpty { listOf("Career data loading...") }, p.id) {
        val fallback = p.careerPaths.ifEmpty { listOf("Career data unavailable") }
        value = runCatching {
            val doc = Firebase.firestore.collection("careerOpportunities").document(p.id).get().await()
            val careers = doc.get("careers") as? List<Map<String, Any?>>
            careers?.mapNotNull { it["title"] as? String }?.takeIf { it.isNotEmpty() } ?: fallback
        }.getOrDefault(fallback)
    }
    var showGraphDialog by remember { mutableStateOf(false) }
    LaunchedEffect(p.id) { showGraphDialog = p.cutoffHistory.isNotEmpty() }


    Scaffold(
        topBar = {
            UniGuideTopBar(
                title = "Programme Details",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { userViewModel.toggleBookmark(programmeId) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) DeepGreen else InkBlack
                        )
                    }
                    IconButton(onClick = {
                        val latestCutoff = p.cutoffHistory.lastOrNull()
                        val trend = p.cutoffHistory.joinToString(" → ") { "${it.first}: ${it.second}" }
                        val shareText = buildString {
                            appendLine("📚 ${p.name}")
                            appendLine("🏫 ${p.institution}")
                            appendLine("✂️ Cut-off Points: ${latestCutoff?.second ?: p.cutoff2023} (${latestCutoff?.first ?: 2023})")
                            appendLine("📊 Trend: $trend")
                            appendLine("🏆 Competitiveness: ${p.tier.name}")
                            appendLine("🎓 Government Cluster: ${p.cluster}")
                            appendLine("💼 Career paths: ${p.careerPaths.take(3).joinToString()}")
                            appendLine()
                            appendLine("Explore more courses on UniGuide 🇰🇪")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share via"))
                    }) {
                        Icon(Icons.Outlined.Share, "Share", tint = InkBlack)
                    }
                }
            )
        },
        containerColor = Creamy,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onOpenAiGuide(p.name, p.institution, p.cluster, p.minimumRequirements)
                },
                containerColor = MidGreen
            ) { Text("✦", color = PureWhite) }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TierBadge(tier = p.tier)
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = p.name,
                    fontFamily = DmSerifDisplay,
                    fontSize = 24.sp,
                    color = InkBlack,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 32.sp
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text(
                    text = p.institution,
                    fontFamily = PlusJakartaSans,
                    fontSize = 16.sp,
                    color = MidGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            // Stats section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                ScoreDisplay(
                    score = p.cutoff2023.toString(),
                    label = "2023 Cutoff",
                    modifier = Modifier.weight(1f)
                )
                ScoreDisplay(
                    score = "${p.trendSymbol} ${p.trendDelta}",
                    label = p.trendDirection.lowercase().replaceFirstChar { it.uppercase() },
                    modifier = Modifier.weight(1f)
                )
            }

            // Historical Trend section
            val historicalData = p.cutoffHistory

            if (historicalData.size >= 2) {
                Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
                    SectionHeader("Cutoff Trend", showSeeAll = false)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp
                    ) {
                        CutoffHistoryChart(
                            dataPoints = historicalData,
                            modifier = Modifier.fillMaxWidth().height(190.dp)
                        )
                    }
                }
            }

            // Content section
            Column(modifier = Modifier.padding(Spacing.md)) {
                SectionHeader("Description", showSeeAll = false)
                Text(
                    text = "This programme provides students with a deep understanding of ${p.name.lowercase()} through rigorous coursework and practical experience. Students will gain the skills necessary to excel in the field and contribute to the industry.",
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.sp,
                    color = SoftBlack,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(Spacing.lg))

                SectionHeader("Minimum Requirements", showSeeAll = false)
                RequirementItem("Mean Grade: ${p.cutoff2023}")
                RequirementItem("Mathematics: B-")
                RequirementItem("English/Kiswahili: C+")
                RequirementItem("Physics: C+")

                Spacer(modifier = Modifier.height(Spacing.lg))

                SectionHeader("Career Opportunities", showSeeAll = false)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    careerTitles.take(6).forEach { career ->
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = LightGreen.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, MidGreen.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = career,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                color = DeepGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.md))
                OutlinedButton(onClick = { showGraphDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("📈 View Cut-off Trend")
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xxl))

            // Action Button
            Button(
                onClick = { userViewModel.toggleCourseList(p) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInCourseList) MidGreen else DeepGreen
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = if (isInCourseList) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isInCourseList) "✓ In My Course List" else "Add to My Course List",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = PureWhite
                )
            }
        }
    }

    if (showGraphDialog) {
        CutoffGraphDialog(
            dataPoints = p.cutoffHistory,
            onDismiss = { showGraphDialog = false }
        )
    }
}

@Composable
private fun CutoffGraphDialog(
    dataPoints: List<Pair<Int, Double>>,
    onDismiss: () -> Unit
) {
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(dataPoints) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = androidx.compose.animation.core.tween(1200))
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, shadowElevation = 8.dp) {
            Column(modifier = Modifier.padding(Spacing.md)) {
                Text("Cut-off Trend", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, color = DeepGreen)
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedCutoffChart(dataPoints = dataPoints, progress = progress.value, modifier = Modifier.fillMaxWidth().height(220.dp))
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Close") }
            }
        }
    }
}

@Composable
private fun AnimatedCutoffChart(
    dataPoints: List<Pair<Int, Double>>,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (dataPoints.size < 2) return@Canvas
        val minScore = dataPoints.minOf { it.second }
        val maxScore = dataPoints.maxOf { it.second }
        val scoreRange = (maxScore - minScore).coerceAtLeast(1.0)
        val xStep = size.width / (dataPoints.size - 1).coerceAtLeast(1)
        val animatedCount = (dataPoints.size * progress).coerceAtLeast(1f).toInt().coerceAtMost(dataPoints.size)
        val points = dataPoints.take(animatedCount).mapIndexed { index, (_, score) ->
            Offset(
                x = index * xStep,
                y = size.height - ((score - minScore) / scoreRange * size.height).toFloat()
            )
        }
        val path = Path().apply {
            points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(path = path, color = MidGreen, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        points.forEachIndexed { i, point ->
            if (progress > 0.8f || i < points.size - 1) {
                drawCircle(color = DeepGreen, radius = 5.dp.toPx(), center = point)
            }
        }
    }
}

@Composable
private fun CutoffHistoryChart(
    dataPoints: List<Pair<Int, Double>>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(12.dp)) {
        Canvas(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)) {
            val minScore = dataPoints.minOf { it.second }
            val maxScore = dataPoints.maxOf { it.second }
            val scoreRange = (maxScore - minScore).coerceAtLeast(1.0)
            val xStep = size.width / (dataPoints.size - 1).coerceAtLeast(1)
            val points = dataPoints.mapIndexed { index, (_, score) ->
                Offset(
                    x = index * xStep,
                    y = size.height - ((score - minScore) / scoreRange * size.height).toFloat()
                )
            }

            repeat(3) { i ->
                val y = size.height * i / 2
                drawLine(
                    color = CreamBorder,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val path = Path().apply {
                points.forEachIndexed { index, point ->
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }

            val fillPath = Path().apply {
                addPath(path)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(MidGreen.copy(alpha = 0.2f), Color.Transparent),
                    startY = 0f,
                    endY = size.height
                )
            )
            drawPath(
                path = path,
                color = MidGreen,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            points.forEach { point ->
                drawCircle(color = DeepGreen, radius = 4.dp.toPx(), center = point)
                drawCircle(color = PureWhite, radius = 2.dp.toPx(), center = point)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dataPoints.forEach { (year, _) ->
                Text(
                    text = year.toString(),
                    fontFamily = PlusJakartaSans,
                    fontSize = 10.sp,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun RequirementItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = SuccessGreen,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontFamily = PlusJakartaSans,
            fontSize = 14.sp,
            color = SoftBlack
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}

@Preview(showBackground = true)
@Composable
fun ProgrammeDetailScreenPreview() {
    EduGuideTheme {
        ProgrammeDetailScreen(programmeId = "p1", onBack = {})
    }
}
