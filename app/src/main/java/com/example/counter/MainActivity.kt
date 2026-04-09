package com.example.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.ui.theme.CounterTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CounterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CounterScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CounterScreen( modifier: Modifier = Modifier) {
    var count by remember { mutableIntStateOf(0) }
    var leftCount by remember { mutableIntStateOf(0) }
    var rightCount by remember { mutableIntStateOf(0) }
    var isCounting by remember { mutableStateOf(false) }
    var countJob: Job? by remember {mutableStateOf(null)}
    var leftJob: Job? by remember { mutableStateOf( null) }
    var rightJob: Job? by remember { mutableStateOf(null) }
    var speed by remember { mutableFloatStateOf(800f) }
    var stoppedCount by remember { mutableIntStateOf(0) }
    val coroutine = rememberCoroutineScope ()
    var resultMessage by remember { mutableStateOf("Match all three to win!") }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxSize().background(Color(0xFFB2DFDB))
    ) {
        Text(
            text = "Slot Machine!",
            fontSize = 50.sp,
            modifier = modifier.padding(top = 40.dp)
        )
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(
                    id = when (leftCount) {
                        0 -> R.drawable.slot_image1
                        1 -> R.drawable.slot_image4
                        2 -> R.drawable.slot_image3
                        else -> R.drawable.slot_image2
                    }
                ),
                contentDescription = "Left Slot",
                modifier = Modifier.size(120.dp)
            )
            Image(
                painter = painterResource(
                    id = when (count) {
                        0 -> R.drawable.slot_image1
                        1 -> R.drawable.slot_image2
                        2 -> R.drawable.slot_image3
                        else -> R.drawable.slot_image4
                    }
                ),
                contentDescription = "Left Slot",
                modifier = Modifier.size(120.dp)
            )
            Image(
                painter = painterResource(
                    id = when (rightCount) {
                        0 -> R.drawable.slot_image1
                        1 -> R.drawable.slot_image3
                        2 -> R.drawable.slot_image4
                        else -> R.drawable.slot_image2
                    }
                ),
                contentDescription = "Left Slot",
                modifier = Modifier.size(120.dp)
            )
        }


        Text(
            text = resultMessage,
            fontSize = 32.sp,
            modifier = Modifier.padding(top = 16.dp)
        )

       /* Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Slider(
                value = speed,
                onValueChange = {speed = it},
                valueRange = 100f..2000f,
                modifier = Modifier.padding(horizontal = 80.dp)
            )
            Text(
                text = "Speed: ${speed.toInt()}"
            )

        }*/
        if (isCounting) {
            Button(
                onClick = {
                    if (stoppedCount == 0) {
                        leftJob?.cancel()
                        leftJob = null
                    } else if (stoppedCount == 1) {
                        countJob?.cancel()
                        countJob = null
                    } else if (stoppedCount == 2) {
                        rightJob?.cancel()
                        rightJob = null
                    }

                    stoppedCount++

                    if (stoppedCount == 3) {
                        isCounting = false

                        resultMessage = if (leftCount == count && count == rightCount) {
                            "🎉✨ JACKPOT!✨🎉"
                        } else {
                            "😢 Try Again! 😢 "
                        }
                    }
                },
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                Text("Stop")
            }

        } else {

            Button(
                onClick = {
                    isCounting = true
                    stoppedCount = 0
                    resultMessage = "Match all three to win!"

                    leftJob = coroutine.launch(Dispatchers.Default) {
                        while (true) {
                            delay(speed.toLong())
                            leftCount = (leftCount + 1) % 4
                        }
                    }

                    countJob = coroutine.launch(Dispatchers.Default) {
                        while (true) {
                            delay((speed * 0.75).toLong())
                            count = (count + 1) % 4
                        }
                    }

                    rightJob = coroutine.launch(Dispatchers.Default) {
                        while (true) {
                            delay((speed * 1.25).toLong())
                            rightCount = (rightCount + 1) % 4
                        }
                    }
                },
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                Text("Start!")
            }
        }
    }

}


