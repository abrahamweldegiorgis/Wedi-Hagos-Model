package com.example.wedihagosbusinessmodel1.ui.note.homeNote

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily


@Composable
fun NoteCard(
    note: Note,
    index: Int,
    isRevealed: Boolean = false,
    onNoteClicked: () -> Unit = {},
) {

    val colorList = remember {
        listOf(
            R.color.Detail_Loan_Table_Header_text14,
            R.color.Detail_Loan_Table_Header_text11,
            R.color.Detail_Loan_Table_Header_text21,
            R.color.Detail_Loan_Table_Header_text18,
            R.color.Detail_Loan_Table_Header_text12,
            R.color.Detail_Loan_Table_Header_text131,
            R.color.Detail_Loan_Table_Header_text16,
            R.color.Detail_Loan_Table_Header_text17,
        )
    }

    val colorIndex = index % colorList.size
    val selectedColor = colorResource(id = colorList[colorIndex])

    Card(
        colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.Detail_Loan_Table_Header_text1).copy(0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .animateContentSize()
            .padding(8.dp)
            .clickable(enabled = isRevealed, onClick =  onNoteClicked )
            .border(width = 0.2.dp, color = selectedColor, shape = CardDefaults.shape),
    ){
        Column(modifier = Modifier.padding(16.dp)){
            Row{
                Text(
                    text = note.title,
                    fontSize = 22.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    color =  selectedColor,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    modifier = Modifier
                        .padding(bottom = 13.dp)
                        .weight(1f)
                )

                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(12.dp)
                        .clip(RoundedCornerShape(Int.MAX_VALUE.dp))
                        .background(color = selectedColor)
                )
            }

            val contentText = if (isRevealed) note.content else "••••••••••"

            Text(
                text = contentText,
                fontSize = 18.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.W500,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}