package ru.skypro.homework.service;

import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

public interface CommentService {

    /**
     * Получает список всех комментариев к объявлению с указанным ID.
     *
     * @param adId идентификатор объявления
     * @return объект {@link Comments}, содержащий количество и список комментариев
     */
    Comments getCommentsByAdId(int adId);

    /**
     * Добавляет новый комментарий к объявлению.
     * Комментарий может оставить только авторизованный пользователь.
     *
     * @param adId       идентификатор объявления
     * @param commentDto объект с текстом комментария
     * @return созданный объект {@link Comment}
     * @throws IllegalStateException    если пользователь не авторизован
     * @throws IllegalArgumentException если объявление не найдено
     */
    Comment addComment(int adId, CreateOrUpdateComment commentDto);

    /**
     * Удаляет комментарий по его ID.
     * Удалить комментарий может только его автор или администратор системы.
     *
     * @param adId      идентификатор объявления (для контекста безопасности)
     * @param commentId идентификатор удаляемого комментария
     * @throws IllegalArgumentException если комментарий не найден
     */
    void deleteComment(int adId, int commentId);

    /**
     * Обновляет текст существующего комментария.
     * Обновить комментарий может только его автор или администратор системы.
     *
     * @param adId       идентификатор объявления
     * @param commentId  идентификатор обновляемого комментария
     * @param commentDto объект с новым текстом комментария
     * @return обновленный объект {@link Comment}
     * @throws IllegalArgumentException если комментарий не найден
     */
    Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto);
}