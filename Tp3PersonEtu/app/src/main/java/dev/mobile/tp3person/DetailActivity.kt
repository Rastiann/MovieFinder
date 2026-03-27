package dev.mobile.tp3person

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import dev.mobile.tp3person.ui.DetailScreen
import dev.mobile.tp3person.ui.theme.Tp3PersonTheme

class DetailActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PERSON = "PERSON_DATA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val personToEdit : Person? = intent.getParcelableExtra(EXTRA_PERSON, Person::class.java)

        setContent {
            Tp3PersonTheme {
                DetailScreen(
                    personToEdit = personToEdit,
                    onSave = { modifiedPerson ->
                        val resultIntent = Intent()
                        resultIntent.putExtra(EXTRA_PERSON, modifiedPerson)
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    },
                    onCancel = {
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                )
            }
        }
    }
}
