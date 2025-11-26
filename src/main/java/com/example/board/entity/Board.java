package com.example.board.entity;

import lombok.*;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "member")
public class Board extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 1500)
    private String content;
    @Builder.Default
    private int hit = 0;
    private String url;

    @ManyToOne(fetch = FetchType.EAGER)  //FetchType.LAZY (지연로딩)
    @JoinColumn(name = "member_email")
    private Member member;

    @Column(name = "private_post", columnDefinition = "TINYINT(1) DEFAULT 0")
    @Builder.Default
    private boolean privatePost = false; // '비공개' 여부 필드, 기본값 false(공개)

    // Setter 추가 (필요한 경우)
    public void setPrivate(boolean privatePost) {
        this.privatePost = privatePost;
    }
}
