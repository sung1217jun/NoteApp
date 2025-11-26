package com.example.board.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank; // NotBlank import 추가
import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class MemberDTO {

    @Email(message = "이메일 형식에 맞지 않습니다.")
    @NotBlank(message = "이메일은 필수 입력 항목입니다.") // 이메일 공백 방지
    private String email;

    @NotBlank(message = "이름은 필수 입력 항목입니다.") // 이름 공백 방지
    private String name;

    // ▼▼▼ [수정] 필드명을 'pw'에서 'password'로 변경 ▼▼▼
    @NotBlank(message = "비밀번호는 필수 입력 항목입니다.") // 비밀번호 공백 방지
    private String password;
    // ▲▲▲ [수정] 필드명을 'pw'에서 'password'로 변경 ▲▲▲

    private LocalDateTime regDate;
    private LocalDateTime modDate;
}