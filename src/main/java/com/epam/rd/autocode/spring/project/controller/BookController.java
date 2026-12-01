package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {


    private final BookService bookService;
    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    @ModelAttribute("ageGroups")
    public AgeGroup[] ageGroups() { return AgeGroup.values(); }

    @ModelAttribute("languages")
    public Language[] languages() { return Language.values(); }

    @ModelAttribute("genres")
    public Genre[] genres() { return Genre.values(); }

    @GetMapping("/allBooks")
    public String allBooks(@RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 5, Sort.by("name"));
        Page<BookDTO> booksPage = bookService.getBooks(keyword, pageable);
        model.addAttribute("booksPage", booksPage);
        model.addAttribute("keyword", keyword);
        return "books/list";
    }

    @GetMapping("/details/{name}")
    public String details(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "books/details";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showAddForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("isEdit", false);
        return "books/form";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String addBook(
            @Valid @ModelAttribute("book") BookDTO bookDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "books/form";
        }
        bookService.addBook(bookDTO);
        redirectAttributes.addFlashAttribute("successMessage", "book.added.success");
        return "redirect:/books/allBooks";
    }

    @GetMapping("/edit/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEditForm(@PathVariable String name, Model model) {
        BookDTO book = bookService.getBookByName(name);
        model.addAttribute("book", book);
        model.addAttribute("originalName", name);
        model.addAttribute("isEdit", true);
        return "books/form";
    }

    @PostMapping("/edit/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateBook(
            @PathVariable String name,
            @Valid @ModelAttribute("book") BookDTO bookDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("originalName", name);
            model.addAttribute("isEdit", true);
            return "books/form";
        }
        bookService.updateBookByName(name, bookDTO);
        redirectAttributes.addFlashAttribute("successMessage", "book.updated.success");
        return "redirect:/books/allBooks";
    }

    @PostMapping("/delete/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteBook(
            @PathVariable String name,
            RedirectAttributes redirectAttributes) {
        bookService.deleteBookByName(name);
        redirectAttributes.addFlashAttribute("successMessage", "book.deleted.success");
        return "redirect:/books/allBooks";
    }
}