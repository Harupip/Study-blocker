package com.studytounlock.ui.lock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.QuestionType
import com.studytounlock.core.model.ReviewCandidate
import com.studytounlock.ui.theme.StudyToUnlockTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LockActivity : ComponentActivity() {
    private val viewModel: LockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyToUnlockTheme {
                val uiState by viewModel.uiState.collectAsState()
                LockScreen(
                    state = uiState,
                    onAnswer = viewModel::answer,
                    onSubmit = viewModel::submit,
                    onDone = { finish() },
                )
            }
        }
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "package_name"
        const val EXTRA_UNLOCK_MINUTES = "unlock_minutes"
        const val EXTRA_QUESTION_SET_ID = "question_set_id"
        const val EXTRA_BLOCK_MODE = "block_mode"
    }
}

@Composable
private fun LockScreen(
    state: LockUiState,
    onAnswer: (Long, String) -> Unit,
    onSubmit: () -> Unit,
    onDone: () -> Unit,
) {
    if (state.result != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = when {
                    !state.result.passed -> "Review incomplete. Try again before opening this app."
                    state.blockMode == AppBlockMode.PERMANENT -> "${state.packageName.substringAfterLast('.')} stays blocked."
                    else -> "You unlocked ${state.packageName.substringAfterLast('.')} for ${state.unlockMinutes} minutes."
                },
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Score: ${state.result.scorePercent}%")
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onDone) {
                Text(if (state.result.passed && state.blockMode != AppBlockMode.PERMANENT) "Continue" else "Close")
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "Do you really want to open ${state.packageName.substringAfterLast('.')} right now?",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Complete this short review to continue. Weak and due items show up first so you reinforce what matters.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Set: ${state.setTitle} • Pass: ${state.passThreshold}%")
        }

        items(state.questions) { question ->
            ReviewQuestionCard(
                candidate = question,
                answer = state.answers[question.questionId].orEmpty(),
                onAnswer = { onAnswer(question.questionId, it) },
            )
        }

        item {
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.questions.isNotEmpty() && state.answers.size == state.questions.size,
            ) {
                Text("Submit review")
            }
        }
    }
}

@Composable
private fun ReviewQuestionCard(
    candidate: ReviewCandidate,
    answer: String,
    onAnswer: (String) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(candidate.prompt, style = MaterialTheme.typography.titleMedium)
            candidate.hint?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))
            when (candidate.questionType) {
                QuestionType.MULTIPLE_CHOICE -> {
                    candidate.options.forEach { option ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            RadioButton(
                                selected = answer == option,
                                onClick = { onAnswer(option) },
                            )
                            Text(
                                text = option,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }
                }
                QuestionType.TYPING,
                QuestionType.FLASHCARD,
                -> {
                    OutlinedTextField(
                        value = answer,
                        onValueChange = onAnswer,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Your answer") },
                    )
                }
            }
        }
    }
}
