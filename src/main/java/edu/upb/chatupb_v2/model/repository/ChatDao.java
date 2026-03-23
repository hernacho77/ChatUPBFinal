package edu.upb.chatupb_v2.model.repository;

import lombok.extern.slf4j.Slf4j;

import java.net.ConnectException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Slf4j
public class ChatDao {


    private DaoHelper<Chat> helper;

    public ChatDao() {
        helper = new DaoHelper<>();
    }

    DaoHelper.ResultReader<Chat> resultReader = result -> {
        Chat prefacturaSync = new Chat();
        if (existColumn(result, Chat.Column.ID)) {
            prefacturaSync.setId(result.getLong(Chat.Column.ID));
        }
        if (existColumn(result, Chat.Column.CONTACT1)) {
            prefacturaSync.setCONTACT1(result.getString(Chat.Column.CONTACT1));
        }
        if (existColumn(result, Chat.Column.CONTACT2)) {
            prefacturaSync.setCONTACT2(result.getString(Chat.Column.CONTACT2));
        }
        return prefacturaSync;
    };

    public static boolean existColumn(ResultSet result, String columnName) {
        try {
            result.findColumn(columnName);
            return true;
        } catch (SQLException sqlex) {
            //log.error("No se encontro la columna: {}", columnName); // log innecesario
        }
        return false;
    }

    public List<Chat> findAll() throws ConnectException, SQLException {
        String query = "SELECT * FROM chat";
        return helper.executeQuery(query, resultReader);
    }

    public boolean exist(String argument) throws ConnectException, SQLException {
        String query = "SELECT count(*) FROM chat WHERE " + argument;
        return helper.executeQueryCount(query, null) == 1;
    }

    public boolean existByCode(String code) throws ConnectException, SQLException {
        String query = "SELECT count(*) FROM chat WHERE code='" + code + "'";
        return helper.executeQueryCount(query, null) == 1;
    }

    public Chat findByCode(String code) throws ConnectException, SQLException {
        String query = "SELECT * FROM chat WHERE code ='" + code + "'";
        System.out.println(query);
        List<Chat> list = helper.executeQuery(query, resultReader);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public void update(String query) throws Exception {
        helper.update(query, null);
    }

    public void save(Chat chat) throws Exception {
        String query = "INSERT INTO chat(contact_1, contact_2) values (?,?)";
        DaoHelper.QueryParameters params = new DaoHelper.QueryParameters() {
            @Override
            public void setParameters(PreparedStatement pst) throws SQLException {
                pst.setString(1, chat.getCONTACT1());
                pst.setString(2, chat.getCONTACT2());
            }
        };
        helper.insert(query, params, chat);
    }

    public void update(Chat chat) throws Exception {//este creo que esta mal
        String query = "UPDATE chat SET contact_2=? WHERE id =?";
        DaoHelper.QueryParameters params = new DaoHelper.QueryParameters() {
            @Override
            public void setParameters(PreparedStatement pst) throws SQLException {
                pst.setString(1, chat.getCONTACT2());
                pst.setString(2, String.valueOf(chat.getId()));
            }
        };
        helper.update(query, params);
    }

    public void update(String query, String conditionWhere) throws SQLException, ConnectException {
        if (query.trim().endsWith("%s")) {
            query = String.format(query, conditionWhere);
        } else {
            query = String.format("%s %s", query, conditionWhere);
        }
        helper.update(query, null);
    }

    public long obtenerOcrearChat(long myIntId, long remoteIntId) throws Exception {
        String queryBusqueda = "SELECT * FROM chat WHERE (contact_1 = ? AND contact_2 = ?) OR (contact_1 = ? AND contact_2 = ?)";
        java.sql.Connection conn = ConnectionDB.getInstance().getConection();
        java.sql.PreparedStatement st = conn.prepareStatement(queryBusqueda);
        st.setLong(1, myIntId);
        st.setLong(2, remoteIntId);
        st.setLong(3, remoteIntId);
        st.setLong(4, myIntId);
        java.sql.ResultSet rs = st.executeQuery();
        if (rs.next()) {
            return rs.getLong("id");
        }

        Chat nuevo = new Chat();
        nuevo.setCONTACT1(String.valueOf(myIntId));
        nuevo.setCONTACT2(String.valueOf(remoteIntId));
        save(nuevo);

        rs = st.executeQuery();
        if (rs.next()) {
            return rs.getLong("id");
        }
        return -1;
    }
}

