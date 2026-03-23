package edu.upb.chatupb_v2.model.repository;

import java.net.ConnectException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface EcontactDao {

    List<Contact> findAll() throws ConnectException, SQLException;

    boolean existColumn(ResultSet result, String columnName) throws ConnectException, SQLException;

    boolean exist(String argument) throws ConnectException, SQLException;

    boolean existByCode(String code) throws ConnectException, SQLException;

    Contact findByCode(String code) throws ConnectException, SQLException;

    void update(String query) throws Exception;

    void save(Contact contact) throws Exception;

}
