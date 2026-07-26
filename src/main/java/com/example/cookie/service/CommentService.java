package com.example.cookie.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.cookie.dto.CreateCommentDto;
import com.example.cookie.dto.UpdateCommentDto;
import com.example.cookie.entity.Comment;
import com.example.cookie.entity.Product;
import com.example.cookie.entity.User;
import com.example.cookie.repository.CommentRepository;

@Service
public class CommentService {

	private final CommentRepository commentRepo;
	private final UserService userService;
	private final ProductService productService;

	public CommentService(CommentRepository commentRepo, UserService userService, ProductService productService) {
		this.commentRepo = commentRepo;
		this.userService = userService;
		this.productService = productService;
	}

	public CreateCommentDto createInitialCommentDtoForCreate(User user, int productId) {
		CreateCommentDto commentDto = new CreateCommentDto();
		commentDto.setUserId(user.getId());
		commentDto.setUsername(user.getUsername());
		commentDto.setImageFileName(user.getImageFileName());
		commentDto.setProductId(productId);
		commentDto.setRating(1);

		return commentDto;
	}

	public UpdateCommentDto createInitialCommentDtoForUpdate(Comment comment, User user) {
		UpdateCommentDto commentDto = new UpdateCommentDto();

		commentDto.setUserId(user.getId());
		commentDto.setUsername(user.getUsername());
		commentDto.setImageFileName(user.getImageFileName());

		commentDto.setProductId(comment.getProduct().getId());

		commentDto.setId(comment.getId());
		commentDto.setRating(comment.getRating());
		commentDto.setDescription(comment.getDescription());

		return commentDto;
	}

	@Transactional(readOnly = true)
	public Comment getCommentById(int commentId) {
		return commentRepo.findById(commentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
	}

	@Transactional(readOnly = true)
	public List<Comment> getCommentsByProduct(Product product) {
		return commentRepo.findByProduct(product);
	}

	@Transactional(readOnly = true)
	public Comment getCommentByUserAndProduct(User user, Product product) {
		return commentRepo.findByUserAndProduct(user, product)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
	}

	@Transactional
	public void addComment(int userId, CreateCommentDto commentDto) {
		User managedUser = userService.getUserById(userId);
		Product product = productService.getProductById(commentDto.getProductId());

		Comment comment = new Comment();
		comment.setRating(commentDto.getRating());
		comment.setDescription(commentDto.getDescription());
		comment.setUser(managedUser);
		comment.setProduct(product);

		commentRepo.save(comment);
	}

	@Transactional
	public void updateComment(int userId, UpdateCommentDto commentDto) {
		User managedUser = userService.getUserById(userId);
		Product product = productService.getProductById(commentDto.getProductId());
		Comment existingComment = getCommentByUserAndProduct(managedUser, product);

		Comment comment = new Comment();
		comment.setId(existingComment.getId());
		comment.setRating(commentDto.getRating());
		comment.setDescription(commentDto.getDescription());
		comment.setUser(managedUser);
		comment.setProduct(product);

		commentRepo.save(comment);
	}

	@Transactional
	public void deleteComment(int userId, int productId) {

		User managedUser = userService.getUserById(userId);
		Product product = productService.getProductById(productId);
		Comment comment = getCommentByUserAndProduct(managedUser, product);

		commentRepo.delete(comment);
	}

}
