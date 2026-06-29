package com.spring.myschedule.shared.result;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Purpose: Encapsulates the execution state of an operation, returning either a success value or an explicit error.
 * Why it exists: Eliminates arbitrary runtime exceptions for predictable domain errors, ensuring referential transparency.
 * How it works: Functional wrapper storing either a non-null payload (Success) or an Error object (Failure).
 * SOLID: Single Responsibility Principle (manages operation outcome representation).
 * Design Pattern: Monad / Result Pattern.
 * Complexity: Time O(1), Space O(1).
 */
public final class Result<T> {
    private final T value;
    private final Error error;
    private final boolean isSuccess;

    private Result(T value, Error error, boolean isSuccess) {
        this.value = value;
        this.error = error;
        this.isSuccess = isSuccess;
    }

    public static <T> Result<T> success(T value) {
        return new Result<>(Objects.requireNonNull(value, "Success value cannot be null"), null, true);
    }

    public static <T> Result<T> failure(Error error) {
        return new Result<>(null, Objects.requireNonNull(error, "Error cannot be null"), false);
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public boolean isFailure() {
        return !isSuccess;
    }

    public T getValue() {
        if (!isSuccess) {
            throw new NoSuchElementException("Cannot retrieve value from a failed Result: " + error.message());
        }
        return value;
    }

    public Error getError() {
        if (isSuccess) {
            throw new NoSuchElementException("Cannot retrieve error from a successful Result.");
        }
        return error;
    }

    public <U> Result<U> map(Function<? super T, ? extends U> mapper) {
        if (isFailure()) {
            return Result.failure(error);
        }
        try {
            return Result.success(mapper.apply(value));
        } catch (Exception ex) {
            return Result.failure(new Error("MAPPING_ERROR", ex.getMessage()));
        }
    }

    public <U> Result<U> flatMap(Function<? super T, Result<U>> mapper) {
        if (isFailure()) {
            return Result.failure(error);
        }
        return mapper.apply(value);
    }

    public Result<T> onSuccess(Consumer<T> action) {
        if (isSuccess) {
            action.accept(value);
        }
        return this;
    }

    public Result<T> onFailure(Consumer<Error> action) {
        if (isFailure()) {
            action.accept(error);
        }
        return this;
    }

    public record Error(String code, String message) {
        public static Error of(String code, String message) {
            return new Error(code, message);
        }
    }
}