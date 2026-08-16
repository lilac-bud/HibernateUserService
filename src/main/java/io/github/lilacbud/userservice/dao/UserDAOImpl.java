package io.github.lilacbud.userservice.dao;

import io.github.lilacbud.userservice.model.User;
import io.github.lilacbud.userservice.utils.HibernateSessionUtil;
import java.util.List;

public class UserDAOImpl implements UserDAO {
    @Override
    public User findById(long id) {
        return HibernateSessionUtil.getSessionFactory().fromTransaction(session -> session.find(User.class, id));
    }

    @Override
    public void save(User user) {
        HibernateSessionUtil.getSessionFactory().inTransaction(session -> session.persist(user));
    }

    @Override
    public void update(User user) {
        HibernateSessionUtil.getSessionFactory().inTransaction(session -> session.merge(user));
    }

    @Override
    public void delete(User user) {
        HibernateSessionUtil.getSessionFactory().inTransaction(session -> session.remove(user));
    }

    @Override
    public List<User> findAll() {
        return HibernateSessionUtil.getSessionFactory().fromTransaction(session -> 
                session.createQuery("from User", User.class).getResultList());
    }
}
