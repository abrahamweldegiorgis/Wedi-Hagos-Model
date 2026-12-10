package com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.reportSignatureCanvas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.applyCanvas
import androidx.core.graphics.createBitmap
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.drawingCanvas.DrawingCanvas
import com.example.wedihagosbusinessmodel1.components.drawingCanvas.PathState
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlin.math.roundToInt


@Composable
fun ReportSignatureDialog(
    isDialogOpen: MutableState<Boolean>,
    capturingViewBound: MutableState<Rect?>,
    drawColor: MutableState<Color>,
    drawBrushSize: MutableState<Float>,
    usedColors: MutableState<MutableSet<Color>>,
    paths: MutableState<MutableList<PathState>>,
    onSignatureCaptured: (ByteArray) -> Unit,
) {

    if (isDialogOpen.value){
        Dialog(
            onDismissRequest = { /*TODO*/ },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {

            val view = LocalView.current

            BackHandler { isDialogOpen.value = false }

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
            ) {
                Column (
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .weight(1f)
                        .onGloballyPositioned {
                            capturingViewBound.value = it.boundsInRoot()
                        }
                ) {
                    DrawingCanvas(
                        drawColor = drawColor,
                        drawBrushSize = drawBrushSize,
                        usedColors = usedColors,
                        paths = paths.value
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row (
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                    ){
                        Button(
                            onClick = { paths.value = mutableListOf() },
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp)
                        ) {
                            Text(text = stringResource(id = R.string.clear), fontFamily = tigrinyaFontFamily, fontSize = 18.sp)
                        }

                        Button(
                            onClick = {
                                val bounds = capturingViewBound.value ?: return@Button
                                val bitmap = createBitmap(
                                    bounds.width.roundToInt(),
                                    bounds.height.roundToInt()
                                ).applyCanvas {
                                    translate(-bounds.left, -bounds.top)
                                    view.draw(this)
                                }

                                val byteArray = ImportantObjects.bitmapToByteArray(bitmap)
                                onSignatureCaptured(byteArray)
                                isDialogOpen.value = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp)
                        ) {
                            Text(text = stringResource(id = R.string.submit), fontFamily = tigrinyaFontFamily, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}