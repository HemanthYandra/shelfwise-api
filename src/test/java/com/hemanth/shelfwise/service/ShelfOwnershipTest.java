package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.UserBookRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShelfOwnershipTest {

    @Mock
    private UserBookRepository userBookRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ShelfService shelfService;

    @Test
    void updateStatus_throwsNotFound_whenBookNotOnUserShelf() {
        ReadingStatus status = ReadingStatus.values()[0];
        when(userBookRepository.findByUserIdAndBookId(2L, 100L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> shelfService.updateStatus(2L, 100L, status));

        verify(userBookRepository, never()).save(any());
    }

    @Test
    void removeFromShelf_throwsNotFound_whenBookNotOnUserShelf() {
        when(userBookRepository.findByUserIdAndBookId(2L, 100L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> shelfService.removeFromShelf(2L, 100L));

        verify(userBookRepository, never()).delete(any());
    }
}