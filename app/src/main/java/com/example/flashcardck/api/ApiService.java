package com.example.flashcardck.api;

import com.example.flashcardck.Topic;
import com.example.flashcardck.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    // ========== AUTHENTICATION ==========
    // Đăng nhập với email/password (gửi JSON)
    @POST("api/auth/login")
    Call<User> loginUser(@Body LoginRequest request);

    // Đăng nhập với Google (gửi idToken dạng JSON)
    @POST("api/auth/google")
    Call<User> loginGoogle(@Body GoogleLoginRequest request);

    // ========== TOPICS & VOCABULARY ==========
    // 1. Lấy danh sách chủ đề
    @GET("api/topics")
    Call<List<Topic>> getTopics();

    // 2. Lấy từ vựng theo ID chủ đề
    @GET("api/vocab/{id}")
    Call<List<VocabModel>> getVocabByTopic(@Path("id") int topicId);

    // 3. Lấy bài nghe theo ID chủ đề
    @GET("api/listening/{id}")
    Call<List<ListeningModel>> getListeningByTopic(@Path("id") int topicId);

    // 4. Thêm từ vựng mới vào chủ đề
    @POST("api/vocab/{topicId}")
    Call<VocabModel> addVocab(@Path("topicId") int topicId, @Body VocabModel vocab);

    // 5. Cập nhật từ vựng
    @PUT("api/vocab/{id}")
    Call<VocabModel> updateVocab(@Path("id") int vocabId, @Body VocabModel vocab);

    // 6. Xóa từ vựng
    @DELETE("api/vocab/{id}")
    Call<Void> deleteVocab(@Path("id") int vocabId);
}