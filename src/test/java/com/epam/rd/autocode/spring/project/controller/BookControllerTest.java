package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    @Test
    void modelAttributes_ReturnEnumValues() {
        assertArrayEquals(AgeGroup.values(), bookController.ageGroups());
        assertArrayEquals(Language.values(), bookController.languages());
        assertArrayEquals(Genre.values(), bookController.genres());
    }

    @Test
    void allBooks_NormalizesNegativePageAndPopulatesModel() {
        Model model = new ConcurrentModel();
        Page<BookDTO> expectedPage = new PageImpl<>(List.of(new BookDTO()));
        PageRequest expectedPageable = PageRequest.of(0, 5, Sort.by("name"));
        when(bookService.getBooks("java", expectedPageable)).thenReturn(expectedPage);
        String view = bookController.allBooks("java", -3, model);
        assertEquals("books/list", view);
        assertSame(expectedPage, model.getAttribute("booksPage"));
        assertEquals("java", model.getAttribute("keyword"));
    }

    @Test
    void details_AddsBookToModelAndReturnsDetailsView() {
        Model model = new ConcurrentModel();
        BookDTO dto = new BookDTO();
        dto.setName("Clean Code");
        when(bookService.getBookByName("Clean Code")).thenReturn(dto);
        String view = bookController.details("Clean Code", model);
        assertEquals("books/details", view);
        assertSame(dto, model.getAttribute("book"));
    }

    @Test
    void showAddForm_PreparesEmptyBookAndFormView() {
        Model model = new ConcurrentModel();
        String view = bookController.showAddForm(model);
        assertEquals("books/form", view);
        assertNotNull(model.getAttribute("book"));
        assertEquals(false, model.getAttribute("isEdit"));
    }

    @Test
    void addBook_WhenValid_SavesAndRedirects() {
        BookDTO dto = new BookDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "book");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = bookController.addBook(dto, bindingResult, model, ra);
        assertEquals("redirect:/books/allBooks", view);
        assertEquals("book.added.success", ra.getFlashAttributes().get("successMessage"));
        verify(bookService).addBook(dto);
    }

    @Test
    void addBook_WhenErrors_ReturnsFormView() {
        BookDTO dto = new BookDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "book");
        bindingResult.reject("invalid");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = bookController.addBook(dto, bindingResult, model, ra);
        assertEquals("books/form", view);
        assertEquals(false, model.getAttribute("isEdit"));
        verifyNoInteractions(bookService);
    }

    @Test
    void showEditForm_PopulatesBookOriginalNameAndIsEdit() {
        Model model = new ConcurrentModel();
        BookDTO dto = new BookDTO();
        when(bookService.getBookByName("Dune")).thenReturn(dto);
        String view = bookController.showEditForm("Dune", model);
        assertEquals("books/form", view);
        assertSame(dto, model.getAttribute("book"));
        assertEquals("Dune", model.getAttribute("originalName"));
        assertEquals(true, model.getAttribute("isEdit"));
    }

    @Test
    void updateBook_WhenValid_UpdatesAndRedirects() {
        BookDTO dto = new BookDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "book");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = bookController.updateBook("Dune", dto, bindingResult, model, ra);
        assertEquals("redirect:/books/allBooks", view);
        assertEquals("book.updated.success", ra.getFlashAttributes().get("successMessage"));
        verify(bookService).updateBookByName("Dune", dto);
    }

    @Test
    void updateBook_WhenErrors_ReturnsFormViewWithOriginalName() {
        BookDTO dto = new BookDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "book");
        bindingResult.reject("invalid");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = bookController.updateBook("Dune", dto, bindingResult, model, ra);
        assertEquals("books/form", view);
        assertEquals("Dune", model.getAttribute("originalName"));
        assertEquals(true, model.getAttribute("isEdit"));
        verifyNoInteractions(bookService);
    }

    @Test
    void deleteBook_DeletesAndRedirects() {
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = bookController.deleteBook("Dune", ra);
        assertEquals("redirect:/books/allBooks", view);
        assertEquals("book.deleted.success", ra.getFlashAttributes().get("successMessage"));
        verify(bookService).deleteBookByName("Dune");
    }
}