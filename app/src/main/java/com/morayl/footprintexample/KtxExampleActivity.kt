package com.morayl.footprintexample

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.morayl.footprint.*

/**
 * You can see examples.
 * Launch this activity and see Logcat. (Default LogTag is "Footprint")
 */
class KtxExampleActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // You write put this.
        footprint() // [KtxExampleActivity#onCreate:41]

        // A param.
        footprint("You can leave message.")
        // [KtxExampleActivity#onCreate:44] You can leave message.

        // Params.
        footprint("You can leave multiple params like", this::class.java, 5, false, "test")
        // [KtxExampleActivity#onCreate:48] You can leave multiple params like class com.morayl.footprintexample.KtxExampleActivity 5 false test

        // With setting LogPriority.
        footprint("You can leave message with set LogPriority", priority = LogPriority.ERROR)
        // [KtxExampleActivity#onCreate:52] You can leave message with set LogPriority (With red colored log.)

        // Show address when you put object(To be exact, output the toString())
        footprint(this)
        // [KtxExampleActivity#onCreate:56] com.morayl.footprintexample.KtxExampleActivity@f7ae936

        // Stand out log in many footprints log
        accentFootprint()
        // [KtxExampleActivity#onCreate:60] (With red colored log.)
        accentFootprint("stand out", "log", 500)
        // [KtxExampleActivity#onCreate:62] stand out log 500 (With red colored log.)

        // Just show log. It's faster than leave because it's not use stacktrace.
        simpleFootprint("simple")
        // simple

        // Params
        simpleFootprint("simple", "multiple", "params", 1, true)
        // simple multiple params 1 true

        // Log receiver with receiving
        val floatValue: Float = 3.5f.withFootprint()
        // [KtxExampleActivity#onCreate:74] 3.5
        val textAndNumber: String = "sample text and float:$floatValue".withFootprint()
        // [KtxExampleActivity#onCreate:76] sample text and float:3.5
        footprint(textAndNumber)
        // [KtxExampleActivity#onCreate:78] sample text and float:3.5
        val text: String = "sample text".withFootprint { it.length }
        // [KtxExampleActivity#onCreate:80] 11
        val intValue: Int = 100.withSimpleFootprint()
        // 100
        val intValue2: Int = 100.withSimpleFootprint { "Number is $it" }
        // Number is 100

        setContent {
            SampleTheme {
                ExampleScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExampleScreen() {
    // You can also put it in a Composable. It is logged every time the Composable is (re)composed.
    footprint("composed") // [KtxExampleActivityKt#ExampleScreen:99] composed

    val activity = LocalActivity.current
    Scaffold(
        topBar = { TopAppBar(title = { Text("Footprint") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SampleButton("Stacktrace") {
                // In a lambda such as onClick, the method name is the one the compiler gives (Outer$lambda$...). The file and line are correct.
                footprint() // [KtxExampleActivityKt#ExampleScreen$lambda$0$0$0$0:115]
                logStacktrace()
            }
            SampleButton("Json") { logJson() }
            SampleButton("Key values") { logKeyValues() }
            SampleButton("Configure") {
                // You can configure Footprint. All params have default, You can set only you want to change.
                // More information of params, see method declaration.
                configFootprint(
                    enable = true,
                    logTag = "FootprintConfigured",
                    logPriority = LogPriority.ERROR,
                    showInternalJsonException = true,
                    forceSimple = true,
                    stacktraceLogLogPriority = LogPriority.DEBUG,
                    jsonIndentCount = 2
                )
                activity?.recreate()
            }
            SampleButton("Configure default") {
                configFootprint(
                    enable = true,
                    logTag = "Footprint",
                    logPriority = LogPriority.DEBUG,
                    showInternalJsonException = false,
                    forceSimple = false,
                    stacktraceLogLogPriority = LogPriority.ERROR,
                    jsonIndentCount = 4
                )
                activity?.recreate()
            }
            SampleButton("Java sample") {
                activity?.startActivity(Intent(activity, ExampleActivity::class.java))
            }
        }
    }
}

private fun logStacktrace() {
    try {
        val str: String? = null
        str!!.length
    } catch (e: NullPointerException) {
        // You can log stacktrace.
        e.stacktraceFootprint()
        /*
         [KtxExampleActivityKt#logStacktrace:159] java.lang.NullPointerException
         at com.morayl.footprintexample.KtxExampleActivityKt.logStacktrace(KtxExampleActivity.kt:156)
         at com.morayl.footprintexample.KtxExampleActivityKt.ExampleScreen$lambda$0$0$0$0(KtxExampleActivity.kt:116)
         at com.morayl.footprintexample.KtxExampleActivityKt.$r8$lambda$HA-E3RUi_Oic_5rv8r7iobYWenE(KtxExampleActivity.kt:0)
         at com.morayl.footprintexample.KtxExampleActivityKt$$ExternalSyntheticLambda1.invoke(D8$$SyntheticClass:0)
         at androidx.compose.foundation.AbstractClickableNode.performClick(Clickable.kt:1694)
         ...
         */
    }

    // You can also use with no params. You can see callers.
    stacktraceFootprint()
    /*
     [KtxExampleActivityKt#logStacktrace:172] java.lang.Throwable
     at com.morayl.footprint.FootprintKt.stacktraceFootprint(Footprint.kt:293)
     at com.morayl.footprint.FootprintKt.stacktraceFootprint$default(Footprint.kt:291)
     at com.morayl.footprintexample.KtxExampleActivityKt.logStacktrace(KtxExampleActivity.kt:172)
     at com.morayl.footprintexample.KtxExampleActivityKt.ExampleScreen$lambda$0$0$0$0(KtxExampleActivity.kt:116)
     at com.morayl.footprintexample.KtxExampleActivityKt.$r8$lambda$HA-E3RUi_Oic_5rv8r7iobYWenE(KtxExampleActivity.kt:0)
     at com.morayl.footprintexample.KtxExampleActivityKt$$ExternalSyntheticLambda1.invoke(D8$$SyntheticClass:0)
     at androidx.compose.foundation.AbstractClickableNode.performClick(Clickable.kt:1694)
     ...
     */
}

private fun logJson() {
    val innerDataClass = SampleData2("name", 3, 5.5f)
    val dataClass = SampleData("hoge", "fuga", 5, true, innerDataClass)

    // Log json.
    jsonFootprint(dataClass)
    /*
     [KtxExampleActivityKt#logJson:191]
     {
        "value1": "hoge",
        "value2": "fuga",
        "value3": 5,
        "value4": true,
        "value5": {
            "count": 3,
            "float": 5.5,
            "name": "name"
        }
     }
     */

    // Log json with receiving
    val dataClass2 = SampleData("hoge2", "fuga2", 5, false, innerDataClass).withJsonFootprint()
    /*
    [KtxExampleActivityKt#logJson:208]
     {
        "value1": "hoge2",
        "value2": "fuga2",
        "value3": 5,
        "value4": false,
        "value5": {
            "count": 3,
            "float": 5.5,
            "name": "name"
        }
     }
     */
    footprint(dataClass2.value1, dataClass2.value2, dataClass2.value3, dataClass2.value4, dataClass2.value5.name)
    // [KtxExampleActivityKt#logJson:223] hoge2 fuga2 5 false name
    val dataClass3 = SampleData("hoge2", "fuga2", 5, false, innerDataClass).withJsonFootprint { it.value5 }
    /*
    [KtxExampleActivityKt#logJson:225]
     {
        "count": 3,
        "float": 5.5,
        "name": "name"
    }
     */
}

private fun logKeyValues() {
    val isCorrect = true
    val wasCorrect = false
    // Log pair.
    pairFootprint("isCorrect" to isCorrect, "wasCorrect" to wasCorrect)
    /*
    [KtxExampleActivityKt#logKeyValues:240]
    isCorrect : true
    wasCorrect : false
     */
    pairFootprint("first" to 1, "second" to "secondValue", "third" to 3.toString())
    /*
    [KtxExampleActivityKt#logKeyValues:246]
    first : 1
    second : secondValue
    third : 3
     */
}

@Composable
private fun SampleButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text)
    }
}

@Composable
private fun SampleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
        content = content,
    )
}

private data class SampleData(
    val value1: String,
    val value2: String,
    val value3: Int,
    val value4: Boolean,
    val value5: SampleData2,
)

private data class SampleData2(
    val name: String,
    val count: Int,
    val float: Float,
)
