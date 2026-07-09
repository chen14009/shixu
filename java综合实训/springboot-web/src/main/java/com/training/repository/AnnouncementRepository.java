package com.training.repository;

import com.training.model.Announcement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class AnnouncementRepository {

    private final JdbcTemplate jdbcTemplate;

    public AnnouncementRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Announcement> announcementRowMapper = new RowMapper<>() {
        @Override
        public Announcement mapRow(ResultSet rs, int rowNum) throws SQLException {
            Announcement anno = new Announcement(
                    rs.getInt("anno_id"),
                    rs.getString("title"),
                    rs.getString("content"),
                    rs.getString("tea_id"),
                    rs.getTimestamp("publish_time"),
                    rs.getInt("target_type"),
                    rs.getString("target_desc")
            );
            try {
                anno.setTeaName(rs.getString("tea_name"));
            } catch (SQLException e) {
                // 忽略，不是所有查询都有这个字段
            }
            try {
                anno.setReceiverCount(rs.getInt("receiver_count"));
            } catch (SQLException e) {
                // 忽略
            }
            try {
                anno.setReadCount(rs.getInt("read_count"));
            } catch (SQLException e) {
                // 忽略
            }
            return anno;
        }
    };

    public int createAnnouncement(String title, String content, String teaId, int targetType, String targetDesc) {
        String sql = "INSERT INTO Announcement (title, content, tea_id, publish_time, target_type, target_desc) VALUES (?, ?, ?, GETDATE(), ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, title);
            ps.setString(2, content);
            ps.setString(3, teaId);
            ps.setInt(4, targetType);
            ps.setString(5, targetDesc);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new RuntimeException("发布公告失败，无法获取公告ID");
        }
        return key.intValue();
    }

    public void addReceivers(int annoId, List<String> stuIds) {
        String sql = "INSERT INTO Announcement_Receiver (anno_id, stu_id, is_read) VALUES (?, ?, '0')";
        for (String stuId : stuIds) {
            jdbcTemplate.update(sql, annoId, stuId);
        }
    }

    public List<Announcement> getAnnouncementsByTeacher(String teaId) {
        String sql = "SELECT a.anno_id, a.title, a.content, a.tea_id, t.tea_name, a.publish_time, a.target_type, a.target_desc, " +
                "(SELECT COUNT(*) FROM Announcement_Receiver r WHERE r.anno_id = a.anno_id) as receiver_count, " +
                "(SELECT COUNT(*) FROM Announcement_Receiver r WHERE r.anno_id = a.anno_id AND r.is_read = '1') as read_count " +
                "FROM Announcement a " +
                "LEFT JOIN Teacher t ON a.tea_id = t.tea_id " +
                "WHERE a.tea_id = ? " +
                "ORDER BY a.publish_time DESC";
        return jdbcTemplate.query(sql, announcementRowMapper, teaId);
    }

    public List<Announcement> getAnnouncementsByStudent(String stuId) {
        String sql = "SELECT a.anno_id, a.title, a.content, a.tea_id, t.tea_name, a.publish_time, a.target_type, a.target_desc, " +
                "1 as receiver_count, " +
                "CASE WHEN r.is_read = '1' THEN 1 ELSE 0 END as read_count " +
                "FROM Announcement a " +
                "LEFT JOIN Teacher t ON a.tea_id = t.tea_id " +
                "INNER JOIN Announcement_Receiver r ON a.anno_id = r.anno_id " +
                "WHERE r.stu_id = ? " +
                "ORDER BY a.publish_time DESC";
        return jdbcTemplate.query(sql, announcementRowMapper, stuId);
    }

    public Announcement getAnnouncementById(int annoId) {
        String sql = "SELECT a.anno_id, a.title, a.content, a.tea_id, t.tea_name, a.publish_time, a.target_type, a.target_desc, " +
                "(SELECT COUNT(*) FROM Announcement_Receiver r WHERE r.anno_id = a.anno_id) as receiver_count, " +
                "(SELECT COUNT(*) FROM Announcement_Receiver r WHERE r.anno_id = a.anno_id AND r.is_read = '1') as read_count " +
                "FROM Announcement a " +
                "LEFT JOIN Teacher t ON a.tea_id = t.tea_id " +
                "WHERE a.anno_id = ?";
        return jdbcTemplate.queryForObject(sql, announcementRowMapper, annoId);
    }

    public boolean markAsRead(int annoId, String stuId) {
        String sql = "UPDATE Announcement_Receiver SET is_read = '1', read_time = GETDATE() WHERE anno_id = ? AND stu_id = ? AND is_read = '0'";
        int rows = jdbcTemplate.update(sql, annoId, stuId);
        return rows > 0;
    }

    public int getUnreadCount(String stuId) {
        String sql = "SELECT COUNT(*) FROM Announcement_Receiver WHERE stu_id = ? AND is_read = '0'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, stuId);
        return count != null ? count : 0;
    }
}
