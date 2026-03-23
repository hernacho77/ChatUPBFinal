package edu.upb.chatupb_v2.model.repository;

import java.net.ConnectException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CacheContacDao implements EcontactDao  {

    private final Map<String, Contact> contactos = new HashMap<>();
    private final EcontactDao econtactDao;

    public CacheContacDao(EcontactDao econtactDao) {
        super();
        this.econtactDao = econtactDao;
    }

    public List<Contact> findAll() throws ConnectException, SQLException {
        if (contactos.isEmpty()){
            List<Contact> list = econtactDao.findAll();
            list.forEach(contact -> contactos.put(contact.getCode(), contact));
            return list;
        }
        return new ArrayList<>(contactos.values());
    }

    public boolean existColumn(ResultSet result, String columnName) throws ConnectException, SQLException {
        return econtactDao.existColumn(result, columnName);
    }

    public boolean exist(String argument) throws ConnectException, SQLException {
        return contactos.values().stream().anyMatch(contact -> contact.getCode().equals(argument) || contact.getName().equals(argument));
    }

    public boolean existByCode(String code) throws ConnectException, SQLException {
        return contactos.containsKey(code);
    }

    public Contact findByCode(String code) throws ConnectException, SQLException {
        return contactos.get(code);
    }

    public void update(String query) throws Exception {
        econtactDao.update(query);
    }

    public void save(Contact contact) throws Exception {
        econtactDao.save(contact);
    }

}
