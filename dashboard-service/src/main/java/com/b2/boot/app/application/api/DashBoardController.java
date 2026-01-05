package com.b2.boot.app.application.api;

import com.b2.boot.core.annotions.validategroup.B2CreateGroup;
import com.b2.boot.core.annotions.validategroup.B2UpdateGroup;
import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import com.b2.boot.app.Infrastructure.form.DashboardRequest;
import com.b2.boot.app.domain.boards.service.IBoardService;
import com.b2.boot.app.Infrastructure.mapper.BoardConvertMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/board")
public class DashBoardController {

    private IBoardService boardService;

    @Autowired
    public void setBoardCaseService(IBoardService boardService) {
        this.boardService = boardService;
    }

    @PostMapping("")
    public BoardDTO create(@RequestBody @Validated(B2CreateGroup.class) DashboardRequest request) {
        BoardDTO boardDTO = BoardConvertMapper.INSTANCE.req2Dto(request);
        return boardService.create(boardDTO);
    }

    @PutMapping("/{mid}")
    public BoardDTO editor(@PathVariable("mid") String mid, @RequestBody @Validated(B2UpdateGroup.class) DashboardRequest request) {
        BoardDTO boardDTO = BoardConvertMapper.INSTANCE.req2Dto(request);
        return boardService.editor(mid,boardDTO);
    }
}
