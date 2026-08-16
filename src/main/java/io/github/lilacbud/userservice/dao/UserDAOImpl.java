package io.github.lilacbud.userservice.dao;

import io.github.lilacbud.userservice.model.User;
import java.util.List;
import static java.util.Objects.requireNonNull;
import org.hibernate.SessionFactory;

public class UserDAOImpl implements UserDAO {
    private final SessionFactory sessionFactory;
    
    public UserDAOImpl(SessionFactory sessionFactory) {
        this.sessionFactory = requireNonNull(sessionFactory, "Session factory must not be null");
    }
    
    @Override
    public User findById(long id) {
        return sessionFactory.fromTransaction(session -> session.find(User.class, id));
    }

    @Override
    public void save(User user) {
        sessionFactory.inTransaction(session -> session.persist(user));
    }

    @Override
    public void update(User user) {
        sessionFactory.inTransaction(session -> session.merge(user));
    }

    @Override
    public void delete(User user) {
        sessionFactory.inTransaction(session -> session.remove(user));
    }

    @Override
    public List<User> findAll() {
        return sessionFactory.fromTransaction(session -> session.createQuery("from User", User.class).getResultList());
    }
}
