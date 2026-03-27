package dev.mobile.tp3person.ui

import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.mobile.tp3person.AddPersonContract
import dev.mobile.tp3person.DetailActivity
import dev.mobile.tp3person.Person
import dev.mobile.tp3person.PersonData



@Composable
fun PersonScreen() {
    val people = PersonData.allPersons.toMutableList()
    val context = LocalContext.current

    val addPersonLauncher = rememberLauncherForActivityResult(
        contract = AddPersonContract()
    ) { result: Person? ->
        if (result != null) {
            people.add(result)
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            Button(
                onClick = {
                    addPersonLauncher.launch(null)
                },
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp)
                    .fillMaxWidth()
            ) {
                Text("Ajouter une personne")
            }

            PersonList(
                persons = people,
                onPersonClick = { person ->
                    Log.d("PersonScreen", "Person clicked: ${person.firstName} ${person.lastName}")

//                    val index = people.indexOfFirst { it.id == person.id }
//                    if (index != -1) {
//                        people[index] = person.toUpercase()
//                    }

                    val editIntent = Intent(context, DetailActivity::class.java)
                    editIntent.putExtra(DetailActivity.EXTRA_PERSON, person)
                    context.startActivity(editIntent)
                }
            )
        }
    }
}

@Composable
fun PersonList(persons: List<Person>, onPersonClick: (Person) -> Unit) {
    LazyColumn {
        items(persons, key = { it.id }) { person ->
            PersonItem(person = person, onClick = {onPersonClick(person)})
        }
    }
}
@Composable
fun PersonItem(person: Person, onClick : () -> Unit ) {
    Text(
        text = "${person.firstName} ${person.lastName}",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp))
}