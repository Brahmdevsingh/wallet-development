package com.wallet.system.exception;

import java.time.Instant;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wallet.system.dto.response.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler
	public ResponseEntity<ApiErrorResponse> hanldeBusinessException(BusinessException ex) {
		ApiErrorResponse response = new ApiErrorResponse(ex.getErrorCode().name(), ex.getMessage(), Instant.now());

		return ResponseEntity.status(mapToHttpStatus(ex.getErrorCode())).body(response);
	}

	@ExceptionHandler
	public ResponseEntity<ApiErrorResponse> hanldeMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining(";"));
		ApiErrorResponse response = new ApiErrorResponse(ErrorCode.VALIDATION_ERROR.name(), message, Instant.now());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	private HttpStatusCode mapToHttpStatus(ErrorCode errorCode) {

		return switch (errorCode) {
		case USER_NOT_FOUND, WALLET_NOT_FOUND: {
			yield HttpStatus.NOT_FOUND;
		}
		case WALLET_ALREADY_EXISTS: {
			yield HttpStatus.CONFLICT;
		}
		case INSUFFICIENT_BALANCE: {
			yield HttpStatus.BAD_REQUEST;
		}
		case DUPLICATE_TRANSACTION: {
			yield HttpStatus.OK;
		}
		case SAME_SOURCE_AND_DESTINATION: {
			yield HttpStatus.BAD_REQUEST;
		}
		default:
			yield HttpStatus.INTERNAL_SERVER_ERROR;
		};
	}
}
