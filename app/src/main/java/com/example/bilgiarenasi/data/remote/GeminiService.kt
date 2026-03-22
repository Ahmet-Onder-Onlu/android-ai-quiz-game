package com.example.bilgiarenasi.data.remote

import android.util.Log
import com.example.bilgiarenasi.BuildConfig
import com.example.bilgiarenasi.data.model.AiGeneratedQuestionModel
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class GeminiService {

    // gemini-2.0-flash is the latest stable/experimental model supporting v1beta features
    private val model = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            temperature = 0.8f
            topK = 40
            topP = 0.95f
            maxOutputTokens = 2048
        },
        safetySettings = listOf(
            SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.MEDIUM_AND_ABOVE),
            SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.MEDIUM_AND_ABOVE),
            SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.MEDIUM_AND_ABOVE),
            SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.MEDIUM_AND_ABOVE),
        )
    )

    suspend fun generateQuestions(
        categoryId: String,
        categoryTitle: String,
        userId: String,
        count: Int = 10
    ): Result<List<AiGeneratedQuestionModel>> = withContext(Dispatchers.IO) {
        val prompt = """
            ${categoryTitle} kategorisinde ${count} adet çoktan seçmeli genel kültür sorusu üret.
            Sorular tam olarak ${count} adet olmalı.
            Zorluk seviyesi karışık olsun.
            Yanıtı SADECE aşağıdaki JSON formatında ver, başka hiçbir metin ekleme. Markdown kod bloğu (```json ... ```) kullanabilirsin.
            
            JSON Şeması:
            [
              {
                "questionText": "Soru metni",
                "optionA": "A şıkkı",
                "optionB": "B şıkkı",
                "optionC": "C şıkkı",
                "optionD": "D şıkkı",
                "correctOption": "A",
                "difficulty": "easy/medium/hard"
              }
            ]
        """.trimIndent()

        try {
            Log.d("GeminiService", "Prompt gönderiliyor: $categoryTitle")
            val response = model.generateContent(prompt)
            val jsonTextResponse = response.text ?: return@withContext Result.failure(Exception("AI boş yanıt döndürdü."))
            
            Log.d("GeminiService", "Ham Yanıt: $jsonTextResponse")

            var cleanJson = jsonTextResponse.trim()
            if (cleanJson.contains("```json")) {
                cleanJson = cleanJson.substringAfter("```json").substringBeforeLast("```").trim()
            } else if (cleanJson.contains("```")) {
                cleanJson = cleanJson.substringAfter("```").substringBeforeLast("```").trim()
            }
            
            val firstBracket = cleanJson.indexOf('[')
            val lastBracket = cleanJson.lastIndexOf(']')
            if (firstBracket == -1 || lastBracket == -1 || firstBracket >= lastBracket) {
                return@withContext Result.failure(Exception("Geçersiz JSON formatı alındı: $cleanJson"))
            }
            cleanJson = cleanJson.substring(firstBracket, lastBracket + 1)

            val jsonArray = JSONArray(cleanJson)
            val questions = mutableListOf<AiGeneratedQuestionModel>()
            
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                questions.add(
                    AiGeneratedQuestionModel(
                        userId = userId,
                        categoryId = categoryId,
                        categoryTitle = categoryTitle,
                        questionText = obj.getString("questionText"),
                        optionA = obj.getString("optionA"),
                        optionB = obj.getString("optionB"),
                        optionC = obj.getString("optionC"),
                        optionD = obj.getString("optionD"),
                        correctOption = obj.getString("correctOption").uppercase(),
                        difficulty = obj.optString("difficulty", "medium"),
                        status = "pending"
                    )
                )
            }
            Result.success(questions)
        } catch (e: Exception) {
            Log.e("GeminiService", "Soru üretme hatası: ${e.message}", e)
            Result.failure(e)
        }
    }
}
