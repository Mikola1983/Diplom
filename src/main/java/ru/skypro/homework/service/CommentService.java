package ru.skypro.homework.service;

import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

public interface CommentService {

    // Получение списка комментариев к объявлению.
    Comments getCommentsByAdId(int adId);

    // Добавление комментария к объявлению.
    Comment addComment(int adId, CreateOrUpdateComment commentDto);

    // Удаление комментария.
    void deleteComment(int adId, int commentId);

    // Обновление комментария.
    Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto);
}