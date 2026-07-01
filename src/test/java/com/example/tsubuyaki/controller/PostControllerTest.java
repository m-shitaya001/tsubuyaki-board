package com.example.tsubuyaki.controller;

import com.example.tsubuyaki.domain.Post;
import com.example.tsubuyaki.service.PostService;
import com.example.tsubuyaki.web.dto.PostForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PostController.class)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostService postService;

    @Test
    @DisplayName("投稿一覧_GET_posts_postsListビューとpostsモデルを返す")
    void getPosts_rendersListViewWithPostsModel() throws Exception {
        Post post = new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z"));
        ReflectionTestUtils.setField(post, "id", 1L);
        List<Post> posts = List.of(post);
        given(postService.findLatestPosts()).willReturn(posts);

        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/list"))
                .andExpect(model().attribute("posts", posts))
                .andExpect(content().string(containsString("href=\"/posts/1\"")))
                .andExpect(content().string(containsString(">hello</a>")));
    }

    @Test
    @DisplayName("投稿一覧_0件のとき_空メッセージを表示する")
    void getPosts_whenEmpty_rendersEmptyMessage() throws Exception {
        given(postService.findLatestPosts()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("まだ投稿はありません")));
    }

    @Test
    @DisplayName("投稿詳細_存在するID_postsDetailビューとpostモデルを返す")
    void getPostDetail_whenFound_rendersDetailViewWithPostModel() throws Exception {
        Post post = new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z"));
        given(postService.findById(1L)).willReturn(Optional.of(post));

        mockMvc.perform(get("/posts/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/detail"))
                .andExpect(model().attribute("post", post))
                .andExpect(content().string(containsString("つぶやき詳細")))
                .andExpect(content().string(containsString("alice")))
                .andExpect(content().string(containsString("hello")))
                .andExpect(content().string(containsString("2026-06-26T10:00:00Z")));
    }

    @Test
    @DisplayName("投稿詳細_存在しないID_404を返す")
    void getPostDetail_whenNotFound_returns404() throws Exception {
        given(postService.findById(999L)).willReturn(Optional.empty());

        mockMvc.perform(get("/posts/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("投稿作成フォーム_GET_postsNew_postsFormビューとpostFormモデルを返す")
    void getPostsNew_rendersFormViewWithPostFormModel() throws Exception {
        mockMvc.perform(get("/posts/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attributeExists("postForm"))
                .andExpect(model().attribute("postForm", instanceOf(PostForm.class)))
                .andExpect(content().string(containsString("<form action=\"/posts\" method=\"post\">")))
                .andExpect(content().string(containsString("name=\"author\"")))
                .andExpect(content().string(containsString("name=\"body\"")));
    }

    @Test
    @DisplayName("投稿登録_正常な入力_投稿を作成して一覧へリダイレクトする")
    void createPost_whenValid_redirectsToPosts() throws Exception {
        mockMvc.perform(post("/posts")
                        .param("author", "alice")
                        .param("body", "hello"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/posts"));

        verify(postService).create("alice", "hello");
    }

    @Test
    @DisplayName("投稿登録_本文空文字_200でフォームを再表示しエラーを表示する")
    void createPost_whenBodyBlank_rendersFormWithError() throws Exception {
        mockMvc.perform(post("/posts")
                        .param("author", "alice")
                        .param("body", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attributeHasFieldErrors("postForm", "body"))
                .andExpect(content().string(containsString("本文を入力してください")));

        verifyNoInteractions(postService);
    }
}
