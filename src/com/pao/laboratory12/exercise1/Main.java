package com.pao.laboratory12.exercise1;

import com.pao.laboratory12.model.Author;
import com.pao.laboratory12.model.Book;
import com.pao.laboratory12.repository.AuthorRepository;
import com.pao.laboratory12.repository.BookRepository;
import com.pao.laboratory12.util.DatabaseConnection;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();

            var schemaUrl = Main.class.getClassLoader().getResource("schema-sqlite.sql");
            if (schemaUrl == null) {
                throw new java.io.FileNotFoundException("Nu am gasit schema-sqlite.sql!");
            }

            String schemaPath = schemaUrl.getPath();
            if (schemaPath.startsWith("/")) schemaPath = schemaPath.substring(1);

            System.out.println("Se incarca schema din: " + schemaPath);

            String intregulSql = Files.readString(Paths.get(schemaPath));

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(intregulSql);
            }

            System.out.println("Toate tabelele au fost create");

            System.out.println("\nTestare CRUD");
            AuthorRepository authorRepo = new AuthorRepository();
            BookRepository bookRepo = new BookRepository();

            Author author = new Author("Mircea Eliade", "Romania");
            authorRepo.save(author);
            System.out.println("Autor salvat cu ID-ul generat automat: " + author.getId());

            Optional<Author> foundAuthor = authorRepo.findById(author.getId());
            foundAuthor.ifPresent(a -> System.out.println("Am citit din DB: " + a));

            if (foundAuthor.isPresent()) {
                Author toUpdate = foundAuthor.get();
                toUpdate.setCountry("Franta");
                authorRepo.update(toUpdate);
                foundAuthor.ifPresent(a -> System.out.println("Tara autorului a fost modificata: " + a));
            }

            Book book = new Book("Maitreyi", author.getId());
            bookRepo.save(book);
            System.out.println("Carte salvata și legata corect de autor: " + book);

            DatabaseConnection.getInstance().close();
            System.out.println("\nAplicația s-a terminat cu succes!");

        } catch (Exception e) {
            System.err.println("Eroare la executie:");
            e.printStackTrace();
        }
    }
}