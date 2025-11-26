package com.example.board.service;

import com.example.board.dto.BoardDTO;
import com.example.board.dto.MemberDTO; // MemberDTO import 추가
import com.example.board.dto.PageRequestDTO;
import com.example.board.dto.PageResultDTO;
import com.example.board.entity.Board;
import com.example.board.entity.Member;
import com.example.board.entity.QBoard;
import com.example.board.repository.BoardRepository;
import com.example.board.repository.MemberRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor //의존성 자동주입
public class BoardServiceImpl implements BoardService {

    private final MemberRepository memberRepository;
    private final BoardRepository boardRepository;

    @Override
    public Long register(BoardDTO dto) {
        Optional<Member> optionalMember = memberRepository.findById(dto.getEmail());
        if(optionalMember.isPresent()){
            Board entity = dtoToEntity(dto);
            Member member = optionalMember.get();
            entity.setMember(member);
            entity = boardRepository.save(entity);
            return entity.getId();
        }
        return null;
    }

    @Override
    public PageResultDTO<BoardDTO, Board> getList(
            PageRequestDTO requestDTO) {
        Pageable pageable = requestDTO.getPageable(Sort.by("id").descending());
        Page<Board> result = boardRepository.findAll(pageable);
        Function<Board, BoardDTO> fn = (this::entityToDto);
        return new PageResultDTO<>(result, fn);
    }

    @Override
    public PageResultDTO<BoardDTO, Board> getListV2(PageRequestDTO requestDTO, MemberDTO member){
        Pageable pageable = requestDTO.getPageable(Sort.by("id").descending());

        // getSearch 호출 시 member 정보 전달
        Page<Board> result = boardRepository.findAll(getSearch(requestDTO, member), pageable);

        Function<Board, BoardDTO> fn = (this::entityToDto);
        return new PageResultDTO<>(result, fn);
    }


    @Override public BoardDTO findById(Long id, boolean hit) {
        Optional<Board> boardOptional = boardRepository.findById(id);
        if(boardOptional.isPresent()){
            Board board = boardOptional.get();
            if(hit){
                board.setHit(board.getHit()+1); //조회수 추가
                board = boardRepository.save(board);
            }
            return entityToDto(board);
        }
        return null;
    }

    @Override public BoardDTO update(BoardDTO dto) {
        Optional<Board> boardOptional = boardRepository.findById(dto.getId());
        if(boardOptional.isPresent()){
            Board entity = boardOptional.get();

            entity.setTitle(dto.getTitle());
            entity.setContent(dto.getContent());
            entity.setUrl(dto.getUrl());
            entity.setPrivatePost(dto.isPrivatePost());

            entity = boardRepository.save(entity);
            return entityToDto(entity);
        }
        return null;
    }


    @Override public int remove(Long id) {
        int result = 0;
        try{
            boardRepository.deleteById(id);
            result = 1;
        }catch (Exception e){
            log.error(e.getMessage());
        }
        return result;
    }

    private BooleanBuilder getSearch(PageRequestDTO requestDto, MemberDTO member){
        String type = requestDto.getType();
        type = type!=null && !type.isEmpty() ? type : "a";

        QBoard qBoard = QBoard.board;
        String keyword = requestDto.getKeyword();
        keyword = keyword!=null&& !keyword.isEmpty() ? keyword : "";
        String filter = requestDto.getFilter();

        // --- 1. 카테고리별 조건 생성 ---
        BooleanBuilder conditionBuilder = new BooleanBuilder();
        if ("public".equals(filter)) {
            conditionBuilder.and(qBoard.privatePost.isFalse());
        } else if ("private".equals(filter)) {
            if (member != null) {
                conditionBuilder.and(qBoard.privatePost.isTrue().and(qBoard.member.email.eq(member.getEmail())));
            } else {
                conditionBuilder.and(qBoard.id.lt(0L)); // 로그인 안했으면 비공개글 절대 안보여줌
            }
        } else { // 'all' 또는 기본값
            conditionBuilder.or(qBoard.privatePost.isFalse());
            if (member != null) {
                conditionBuilder.or(qBoard.privatePost.isTrue().and(qBoard.member.email.eq(member.getEmail())));
            }
        }

        // --- 2. 검색어 처리 로직 ---
        BooleanBuilder searchBuilder = new BooleanBuilder();
        switch (type){
            case "a": {
                BooleanExpression allExp = qBoard.title.contains(keyword);
                BooleanExpression contentExp =  qBoard.content.contains(keyword);
                BooleanExpression writerExp =  qBoard.member.name.contains(keyword);
                searchBuilder.and(allExp.or(contentExp).or(writerExp));
                break;
            }
            case "t":
                searchBuilder.and(qBoard.title.contains(keyword));
                break;
            case "c":
                searchBuilder.and(qBoard.content.contains(keyword));
                break;
            case "w":
                searchBuilder.and(qBoard.member.name.contains(keyword));
                break;
        }

        // --- 3. 최종 조건 결합 ---
        conditionBuilder.and(searchBuilder);
        conditionBuilder.and(qBoard.id.gt(0L));

        return conditionBuilder;
    }
}