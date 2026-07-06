package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.service.CommentService;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private static int nextId = 1;

    @Override
    public Comments getCommentsByAdId(int adId) {
        Comments comments = new Comments();
        comments.setCount(0);
        comments.setResults(Collections.emptyList());
        return comments;
    }

    @Override
    public Comment addComment(int adId, CreateOrUpdateComment commentDto) {
        Comment comment = new Comment();
        comment.setPk(nextId++); // Эмуляция ID
        comment.setText(commentDto.getText());
        return comment;
    }

    @Override
    public void deleteComment(int adId, int commentId) {
        // Логика удаления.
    }

    @Override
    public Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto) {
        Comment comment = new Comment();
        comment.setPk(commentId);
        comment.setText(commentDto.getText());
        return comment;
    }
}
