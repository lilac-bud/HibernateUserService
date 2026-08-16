package io.github.lilacbud.userservice.utils;

import io.github.lilacbud.userservice.model.User;
import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class HibernateSessionUtil {
    private static SessionFactory sessionFactory;
    
    private HibernateSessionUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration().configure();
                configuration.addAnnotatedClass(User.class);
                StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder()
                        .applySettings(configuration.getProperties());
                sessionFactory = configuration.buildSessionFactory(builder.build());
            } catch (HibernateException e) {
                throw new HibernateException("Initial SessionFactory creation failed", e);
            }
        }
        return sessionFactory;
    }
}
