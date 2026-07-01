package com.example.tsubuyaki.service;

import com.example.tsubuyaki.domain.Post;
import com.example.tsubuyaki.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("投稿一覧_Repositoryの最新50件取得結果_そのまま返す")
    void findLatestPosts_returnsRepositoryResult() {
        List<Post> posts = List.of(new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z")));
        given(postRepository.findTop50ByOrderByCreatedAtDesc()).willReturn(posts);

        List<Post> result = postService.findLatestPosts();

        assertThat(result).isSameAs(posts);
        verify(postRepository).findTop50ByOrderByCreatedAtDesc();
        verifyNoMoreInteractions(postRepository);
    }

    @Test
    @DisplayName("投稿詳細_idに一致する投稿_Repositoryの検索結果を返す")
    void findById_returnsRepositoryResult() {
        Optional<Post> post = Optional.of(new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z")));
        given(postRepository.findById(1L)).willReturn(post);

        Optional<Post> result = postService.findById(1L);

        assertThat(result).isSameAs(post);
        verify(postRepository).findById(1L);
        verifyNoMoreInteractions(postRepository);
    }

    @Test
    @DisplayName("投稿登録_authorとbody_作成日時を付けてRepositoryへ保存する")
    void create_savesPost() {
        Post savedPost = new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z"));
        given(postRepository.save(any(Post.class))).willReturn(savedPost);

        Post result = postService.create("alice", "hello");

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertThat(result).isSameAs(savedPost);
        assertThat(captor.getValue().getAuthor()).isEqualTo("alice");
        assertThat(captor.getValue().getBody()).isEqualTo("hello");
        assertThat(captor.getValue().getCreatedAt()).isNotNull();
        verifyNoMoreInteractions(postRepository);
    }
}
