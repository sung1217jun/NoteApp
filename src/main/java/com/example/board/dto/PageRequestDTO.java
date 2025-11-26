package com.example.board.dto;


import lombok.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Data

@AllArgsConstructor
@Builder
@ToString
public class PageRequestDTO {
    @Builder.Default
    private int page = 1;
    @Builder.Default
    private int size = 10;

    //검색용
    private String type;
    private String keyword;

    // ▼▼▼ 이 필드가 추가되었습니다 ▼▼▼
    @Builder.Default
    private String filter = "all"; // 'all', 'public', 'private' 값을 가짐

    // ▼▼▼ 기본 생성자가 수정되었습니다 ▼▼▼
    public PageRequestDTO(){
        this.page = 1;
        this.size = 10;
        this.filter = "all"; // filter 기본값 'all'로 설정
    }

    public Pageable getPageable(Sort sort){
        return PageRequest.of(this.page-1, this.size, sort);
    }
}
