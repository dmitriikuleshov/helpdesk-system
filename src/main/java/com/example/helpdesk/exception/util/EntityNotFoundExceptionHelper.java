package com.example.helpdesk.exception.util;

import com.example.helpdesk.exception.customexceptions.EntityNotFoundException;
import org.springframework.data.repository.CrudRepository;

public final class EntityNotFoundExceptionHelper {
    
    private EntityNotFoundExceptionHelper() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static <T, ID> T findByIdOrThrow(CrudRepository<T, ID> repository, ID id, String entityName) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(entityName, id));
    }

    public static <T, ID> void existsOrThrow(CrudRepository<T, ID> repository, ID id, String entityName) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(entityName, id);
        }
    }
}

