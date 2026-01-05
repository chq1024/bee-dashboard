package com.b2.boot.app.service.boards;

import com.b2.boot.core.common.B2Exception;
import com.b2.boot.core.utils.B2Session;
import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import com.b2.boot.app.Infrastructure.utils.AdvancedFilterUtil;
import com.b2.boot.app.domain.boards.service.IBoardService;
import com.b2.boot.app.domain.boards.po.Board;
import com.b2.boot.app.Infrastructure.mapper.BoardConvertMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoardServiceImpl implements IBoardService {

    @Override
    @Transactional
    public BoardDTO create(BoardDTO boardDTO) {
        boolean isTab = AdvancedFilterUtil.isTab(boardDTO.getTab());
        if (!isTab) {
            throw new B2Exception("当前视图不可创建");
        }
        Board board = Board.init(boardDTO.getTab());
        board = BoardConvertMapper.INSTANCE.copy2Domain(boardDTO, board);
        board = board.create();
        return BoardConvertMapper.INSTANCE.toDto(board);
    }

    @Override
    @Transactional
    public BoardDTO editor(String bid, BoardDTO boardDTO) {
        Board board = Board.one(bid, () -> new B2Exception("未查询到匹配数据"));
        permissionCheck(B2Session.uid(), board.getCreator());
        board = BoardConvertMapper.INSTANCE.copy2Domain(boardDTO, board);
        Board.update(board, () -> new B2Exception("操作失败，请刷新后重试"));
        return BoardConvertMapper.INSTANCE.toDto(board);
    }

    @Override
    @Transactional
    public void delete(String bid) {
        Board board = Board.one(bid, () -> new B2Exception("未查询到匹配数据"));
        permissionCheck(B2Session.uid(), board.getCreator());
        Board.deleteByMid(bid);
    }

    private void permissionCheck(Long uid, Long creator) {
        if (uid.equals(creator)) {
            throw new B2Exception("您无权限操作");
        }
    }
}
