package com.gustavo.miproyect1.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Inicializamos el DataStore con un nombre específico
private val Context.dataStore by preferencesDataStore(name = "review_prefs")

class ReviewPreferences(private val context: Context) {

    // Creamos la llave exacta que pide el PDF
    private val DRAFT_KEY = stringPreferencesKey("draft_content")

    // Flujo de lectura para el borrador
    val draftContent: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[DRAFT_KEY] ?: ""
    }

    // Función suspendida para escribir/guardar el borrador en disco
    suspend fun saveDraft(content: String) {
        context.dataStore.edit { preferences ->
            preferences[DRAFT_KEY] = content
        }
    }
}