package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void getAllBooks_MapsAllEntitiesToDtos() {
        Book b1 = new Book();
        Book b2 = new Book();
        BookDTO d1 = new BookDTO();
        BookDTO d2 = new BookDTO();
        when(bookRepository.findAll()).thenReturn(List.of(b1, b2));
        when(modelMapper.map(b1, BookDTO.class)).thenReturn(d1);
        when(modelMapper.map(b2, BookDTO.class)).thenReturn(d2);

        List<BookDTO> result = bookService.getAllBooks();

        assertEquals(List.of(d1, d2), result);
    }

    @Test
    void getBookByName_WhenFound_ReturnsMappedDto() {
        Book book = new Book();
        BookDTO dto = new BookDTO();
        when(bookRepository.findByName("Dune")).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(dto);

        assertSame(dto, bookService.getBookByName("Dune"));
    }

    @Test
    void getBookByName_WhenNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName("Unknown")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookService.getBookByName("Unknown"));
    }

    @Test
    void searchByNamePart_WhenBlankOrNull_ReturnsAllBooks() {
        Book book = new Book();
        BookDTO dto = new BookDTO();
        when(bookRepository.findAll()).thenReturn(List.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(dto);

        assertEquals(1, bookService.searchByNamePart("   ").size());
        assertEquals(1, bookService.searchByNamePart(null).size());
        verify(bookRepository, never()).searchByNamePart(any());
    }

    @Test
    void searchByNamePart_WhenNonBlank_TrimsAndSearchesByPart() {
        Book book = new Book();
        BookDTO dto = new BookDTO();
        when(bookRepository.searchByNamePart("Java")).thenReturn(List.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(dto);

        List<BookDTO> result = bookService.searchByNamePart("  Java  ");

        assertEquals(1, result.size());
        verify(bookRepository).searchByNamePart("Java");
    }

    @Test
    void updateBookByName_WhenNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName("Missing")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookService.updateBookByName("Missing", new BookDTO()));
    }

    @Test
    void updateBookByName_WhenNewNameBelongsToAnotherBook_ThrowsAlreadyExistException() {
        Book existingBook = new Book();
        existingBook.setId(1L);
        existingBook.setName("Old Name");

        Book anotherBook = new Book();
        anotherBook.setId(2L);
        anotherBook.setName("Taken Name");

        BookDTO update = new BookDTO();
        update.setName("Taken Name");

        when(bookRepository.findByName("Old Name")).thenReturn(Optional.of(existingBook));
        when(bookRepository.findByName("Taken Name")).thenReturn(Optional.of(anotherBook));

        assertThrows(AlreadyExistException.class, () -> bookService.updateBookByName("Old Name", update));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookByName_WhenValid_PreservesIdAndSaves() {
        Book book = new Book();
        book.setId(5L);
        book.setName("Dune");

        BookDTO update = new BookDTO();
        update.setName("Dune Messiah");

        Book saved = new Book();
        saved.setId(5L);
        saved.setName("Dune Messiah");
        BookDTO resultDto = new BookDTO();

        when(bookRepository.findByName("Dune")).thenReturn(Optional.of(book));
        when(bookRepository.findByName("Dune Messiah")).thenReturn(Optional.empty());
        doNothing().when(modelMapper).map(update, book);
        when(bookRepository.save(book)).thenReturn(saved);
        when(modelMapper.map(saved, BookDTO.class)).thenReturn(resultDto);

        BookDTO res = bookService.updateBookByName("Dune", update);

        assertSame(resultDto, res);
        assertEquals(5L, book.getId());
        verify(modelMapper).map(update, book);
        verify(bookRepository).save(book);
    }

    @Test
    void deleteBookByName_WhenFound_DeletesBook() {
        Book book = new Book();
        when(bookRepository.findByName("Dune")).thenReturn(Optional.of(book));

        bookService.deleteBookByName("Dune");

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteBookByName_WhenNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName("Dune")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookService.deleteBookByName("Dune"));
    }

    @Test
    void addBook_WhenDuplicateName_ThrowsAlreadyExistException() {
        BookDTO dto = new BookDTO();
        dto.setName("Dune");
        when(bookRepository.findByName("Dune")).thenReturn(Optional.of(new Book()));

        assertThrows(AlreadyExistException.class, () -> bookService.addBook(dto));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void addBook_WhenUnique_MapsSavesAndReturnsDto() {
        BookDTO input = new BookDTO();
        input.setName("Dune");
        Book entity = new Book();
        Book saved = new Book();
        BookDTO output = new BookDTO();

        when(bookRepository.findByName("Dune")).thenReturn(Optional.empty());
        when(modelMapper.map(input, Book.class)).thenReturn(entity);
        when(bookRepository.save(entity)).thenReturn(saved);
        when(modelMapper.map(saved, BookDTO.class)).thenReturn(output);

        assertSame(output, bookService.addBook(input));
    }

    @Test
    void getBooks_UsesFindAllWhenKeywordBlankAndFilterWhenKeywordPresent() {
        Pageable pageable = PageRequest.of(0, 5);
        Book book = new Book();
        BookDTO dto = new BookDTO();
        when(bookRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(book)));
        when(bookRepository.findByNameContainingIgnoreCase("spring", pageable))
                .thenReturn(new PageImpl<>(List.of(book)));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(dto);

        Page<BookDTO> allPage = bookService.getBooks("  ", pageable);
        Page<BookDTO> filteredPage = bookService.getBooks("spring", pageable);

        assertEquals(1, allPage.getTotalElements());
        assertEquals(1, filteredPage.getTotalElements());
    }
}