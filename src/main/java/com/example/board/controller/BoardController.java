package com.example.board.controller;

import com.example.board.dto.MemberDTO;
import com.example.board.entity.Board;
import com.example.board.service.BoardService;
import com.example.board.dto.BoardDTO;
import com.example.board.dto.PageRequestDTO;
import com.example.board.dto.PageResultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@Controller
public class BoardController {

    private final BoardService boardService;

    @Autowired
    public BoardController(BoardService boardService){
        this.boardService = boardService;
    }

    //메인 목록화면
    @GetMapping("/")
    public String main(){
        log.info("list");
        return "redirect:/list";
    }

    //목록 화면
    @GetMapping("/list")
    public String list(PageRequestDTO pageRequestDTO, Model model,
                       @SessionAttribute(name = "member", required = false) MemberDTO member){ // 1. 세션 정보 받기
        log.info("list pageRequestDTO:{}", pageRequestDTO);

        //검색어 디폴트
        PageRequestDTO requestDTO = pageRequestDTO;
        requestDTO.setType(requestDTO.getType()==null?"a":requestDTO.getType());

        // 2. 서비스 호출 시 member 정보 전달
        PageResultDTO<BoardDTO, Board> result = boardService.getListV2(pageRequestDTO, member);

        model.addAttribute("result", result);
        model.addAttribute("request", requestDTO);
        return "/list";
    }

    //신규생성 화면
    @GetMapping("/write")
    public String write(@SessionAttribute(name = "member", required = false) MemberDTO member){
        log.info("write");
        if(member==null){
            return "redirect:/login";
        }
        return "/write";
    }

    //신규저장
    @PostMapping("/write")
    public String doWrite(@RequestParam("img") MultipartFile file, // MultipartFile을 먼저 받습니다.
                          BoardDTO dto,
                          RedirectAttributes redirectAttributes,
                          @SessionAttribute(name = "member", required = false) MemberDTO member){

        log.info("폼에서 전달받은 isPrivate 값: " + dto.isPrivatePost()); // 이제 true가 찍힐 겁니다.

        if(member == null){
            return "redirect:/login";
        }

        if (file != null && !file.isEmpty()) {
            try {
                String savePath = "C:/Users/user/Desktop/NewBoard/src/main/resources/static/uploads/";

                File saveDir = new File(savePath);
                if (!saveDir.exists()) {
                    saveDir.mkdirs();
                }

                String originalFileName = file.getOriginalFilename();
                String uuid = UUID.randomUUID().toString();
                String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
                String savedFileName = uuid + extension;

                file.transferTo(new File(savePath + savedFileName));

                dto.setUrl("/uploads/" + savedFileName);

            } catch (IOException e) {
                log.error("file upload error", e);
            }
        }

        dto.setEmail(member.getEmail());
        Long id = boardService.register(dto);

        if(id != null && id > 0L){
            redirectAttributes.addFlashAttribute("msg", "등록 되었습니다");
        }
        return "redirect:/list";
    }


    //상세조회 화면
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable(name = "id") Long id, Model model,
                         @SessionAttribute(name = "member", required = false) MemberDTO member){
        log.info("detail id:" + id);
        BoardDTO boardDTO = boardService.findById(id, true);

        if(boardDTO == null){
            return "redirect:/list";
        }

        // --- 접근 제어 로직 시작 ---
        if (boardDTO.isPrivatePost()) {
            log.info("이 글은 비공개입니다. 접근 제어를 시작합니다.");
            log.info("현재 로그인 사용자: " + (member != null ? member.getEmail() : "없음(로그아웃 상태)"));
            log.info("글 작성자: " + boardDTO.getEmail());

            if (member == null) {
                log.warn("비로그인 사용자가 비공개 글에 접근 시도: " + id);
                return "redirect:/list";
            }
            if (!boardDTO.getEmail().equals(member.getEmail())) {
                log.warn("작성자가 아닌 사용자가 비공개 글에 접근 시도: " + id + ", 접근자: " + member.getEmail());
                return "redirect:/list";
            }
        }
        // --- 접근 제어 로직 끝 ---

        model.addAttribute("dto", boardDTO);
        return "/detail";
    }

    //수정 화면
    @GetMapping("/modify/{id}")
    public String modify(@PathVariable Long id, Model model
            , @SessionAttribute(name = "member", required = false) MemberDTO member){
        log.info("modify");
        if(member==null){
            return "redirect:/login";
        }
        BoardDTO boardDTO = boardService.findById(id, false);
        if(boardDTO==null){
            return "redirect:/list";
        }
        model.addAttribute("dto", boardDTO);
        return "/modify";
    }

    //수정
    @PostMapping("/modify")
    public String update(BoardDTO dto){
        log.info("update dto:{}", dto);
        BoardDTO boardDTO = boardService.update(dto);
        if(boardDTO==null || boardDTO.getId()==null){
            return "redirect:/list";
        }
        return "redirect:/detail/"+dto.getId();
    }

    //삭제
    @PostMapping("/remove")
    @ResponseBody
    public ResponseEntity<Object> remove(@RequestBody Map<String, Object> map){
        log.info("remove map:{}", map);
        int tempId = (int) map.get("id");
        if((long) tempId ==0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("삭제를 하지 못했습니다.");
        }

        int result = boardService.remove((long) tempId);
        Map<String, String> res = new HashMap<>();
        //res.put("result", result);
        if(result>0){
            res.put("msg", "삭제가 되었습니다.");
        }else{
            res.put("msg", "삭제를 하지 못했습니다.");
        }
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}
