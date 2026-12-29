package com.cure.studentrest.student;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Data access using Spring {@link JdbcTemplate} — the approved JDBC abstraction.
 * No ORM / JPA, in line with governance policy DB-001.
 */
@Repository
public class StudentRepository {

    private static final RowMapper<Student> MAPPER =
            (rs, rowNum) -> new Student(rs.getLong("id"), rs.getString("name"), rs.getString("email"));

    private final JdbcTemplate jdbc;

    public StudentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Student> findAll() {
        return jdbc.query("SELECT id, name, email FROM students ORDER BY id", MAPPER);
    }

    public Optional<Student> findById(long id) {
        return jdbc.query("SELECT id, name, email FROM students WHERE id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Student create(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO students(name, email) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, student.name());
            ps.setString(2, student.email());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return new Student(key == null ? null : key.longValue(), student.name(), student.email());
    }

    public int update(long id, Student student) {
        return jdbc.update("UPDATE students SET name = ?, email = ? WHERE id = ?",
                student.name(), student.email(), id);
    }

    public int delete(long id) {
        return jdbc.update("DELETE FROM students WHERE id = ?", id);
    }
}
