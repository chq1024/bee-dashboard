package com.b2.boot.app.domain.boards.service;

import com.b2.boot.app.Infrastructure.dto.BoardDTO;

public interface IBoardService {

    BoardDTO create(BoardDTO boardDTO);

    BoardDTO editor(String mid,BoardDTO boardDTO);

    void delete(String bid);
}
