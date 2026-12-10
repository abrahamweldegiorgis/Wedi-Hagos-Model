package com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.reportSignatureCanvas

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.drawingCanvas.PathState
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.ReportSubmission
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportViewModel
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@SuppressLint("MutableCollectionMutableState")
@Composable
fun  ReportCaptureSignature(
    reportSubmission: ReportSubmission,
    isReporter: Boolean, // true for investor, false for farmer
    todayReportViewModel: TodayReportViewModel,
) {
    val path = remember { mutableStateOf(mutableListOf<PathState>()) }
    val capturingViewBound = remember { mutableStateOf<Rect?>(null) }
    val isDialogOpen = remember { mutableStateOf(false) }
    val drawColor = remember { mutableStateOf(Color.Black) }
    val drawBrushSize = remember { mutableFloatStateOf(14f) }
    val usedColors = remember { mutableStateOf(mutableSetOf(Color.Black, Color.White, Color.Gray)) }

    path.value.add(
        PathState(
            path = Path(),
            color = drawColor.value,
            strokeWidth = drawBrushSize.floatValue
        )
    )

    ReportSignatureDialog(
        isDialogOpen = isDialogOpen,
        capturingViewBound = capturingViewBound,
        drawColor = drawColor,
        drawBrushSize = drawBrushSize,
        usedColors = usedColors,
        paths = path,
        onSignatureCaptured = { byteArray ->
            if (isReporter) {
                todayReportViewModel.updateReporterSignature(reportSubmission, byteArray)
            } else {
                todayReportViewModel.updateReviewerSignature(reportSubmission,byteArray)
            }
        }
    )

    val signature = if (isReporter) reportSubmission.reporterSignature else reportSubmission.reviewerSignature

    Box(
        modifier = Modifier
            .padding(3.dp)
            .fillMaxWidth()
            .heightIn(max = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(0.01.dp, colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f), RoundedCornerShape(10.dp))
            .clickable { isDialogOpen.value = true }
    ) {
        signature?.let {
            val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size)
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Saved Signature",
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))

            )
        } ?: Text(
            stringResource(id = R.string.click_here_to_sign),
            fontFamily = tigrinyaFontFamily,
            fontSize = 15.sp,
            fontStyle = FontStyle.Italic,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .wrapContentSize(Alignment.Center)
        )

        Box(modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .fillMaxHeight()
            .background(Color.Transparent.copy(0.03f))
        )
    }
}