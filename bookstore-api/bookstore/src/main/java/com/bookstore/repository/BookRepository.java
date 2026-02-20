package com.bookstore.repository;

import com.bookstore.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    Page<Book> findByGenreIgnoreCase(String genre, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.authors) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Book> searchByTitleOrAuthor(@Param("search") String search, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
           "(:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.authors) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))")
    Page<Book> findWithFilters(@Param("search") String search, @Param("genre") String genre, Pageable pageable);
}
