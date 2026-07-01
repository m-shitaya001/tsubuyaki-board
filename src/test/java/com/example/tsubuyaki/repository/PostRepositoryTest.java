package com.example.tsubuyaki.repository;

import com.example.tsubuyaki.domain.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("h2")
class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    @DisplayName("投稿一覧_51件あるとき_新着順で最大50件を返す")
    void findTop50ByOrderByCreatedAtDesc_returnsLatest50() {
        Instant baseTime = Instant.parse("2026-06-26T00:00:00Z");
        List<Post> posts = IntStream.rangeClosed(0, 50)
                .mapToObj(index -> new Post(
                        "user" + index,
                        "body" + index,
                        baseTime.plusSeconds(index)))
                .toList();
        postRepository.saveAll(posts);

        List<Post> result = postRepository.findTop50ByOrderByCreatedAtDesc();

        assertThat(result).hasSize(50);
        assertThat(result.get(0).getBody()).isEqualTo("body50");
        assertThat(result.get(49).getBody()).isEqualTo("body1");
        assertThat(result).extracting(Post::getBody).doesNotContain("body0");
        assertThat(result).extracting(Post::getCreatedAt).isSortedAccordingTo((left, right) -> right.compareTo(left));
    }

    @Test
    @DisplayName("投稿登録_正常なPostを保存_DBの行数が1件増える")
    void save_whenValidPost_increasesRowCount() {
        long beforeCount = postRepository.count();

        Post savedPost = postRepository.save(new Post("alice", "hello", Instant.parse("2026-06-26T10:00:00Z")));

        assertThat(postRepository.count()).isEqualTo(beforeCount + 1);
        assertThat(savedPost.getId()).isNotNull();
    }
}
