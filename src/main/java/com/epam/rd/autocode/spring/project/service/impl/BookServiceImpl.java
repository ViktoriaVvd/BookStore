package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<BookDTO> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        return books.stream()
                .map(book -> modelMapper.map(book, BookDTO.class))
                .toList();
    }

    @Override
    public BookDTO getBookByName(String name) {
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("error.book.notFound"));
        return modelMapper.map(book, BookDTO.class);
    }

    @Override
    public List<BookDTO> searchByNamePart(String name) {
        String query = name == null ? "" : name.trim();
        if (query.isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchByNamePart(query)
                .stream()
                .map(book -> modelMapper.map(book, BookDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public BookDTO updateBookByName(String name, BookDTO updateBook) {
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("error.book.notFound"));
        if (updateBook.getName() != null && !updateBook.getName().equals(book.getName())) {
            bookRepository.findByName(updateBook.getName()).ifPresent(existing -> {
                if (!existing.getId().equals(book.getId())) {
                    throw new AlreadyExistException("error.book.alreadyExists");
                }
            });
        }
        Long id = book.getId();
        modelMapper.map(updateBook, book);
        book.setId(id);
        Book saved = bookRepository.save(book);
        return modelMapper.map(saved, BookDTO.class);
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("error.book.notFound"));
        bookRepository.delete(book);
    }

    @Override
    @Transactional
    public BookDTO addBook(BookDTO book) {
        if (book.getName() != null && bookRepository.findByName(book.getName()).isPresent()) {
            throw new AlreadyExistException("error.book.alreadyExists");
        }
        Book entity = modelMapper.map(book, Book.class);
        Book saved = bookRepository.save(entity);
        return modelMapper.map(saved, BookDTO.class);
    }
    public Page<BookDTO> getBooks(String keyword, Pageable pageable) {
        Page<Book> page = (keyword == null || keyword.isBlank())
                ? bookRepository.findAll(pageable)
                : bookRepository.findByNameContainingIgnoreCase(keyword, pageable);
        return page.map(b -> modelMapper.map(b, BookDTO.class));
    }
}