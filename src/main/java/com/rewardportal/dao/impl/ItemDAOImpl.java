package com.rewardportal.dao.impl;

import com.rewardportal.dao.ItemDAO;
import com.rewardportal.model.Item;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class ItemDAOImpl implements ItemDAO {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public Item findById(Long id) {
        return sessionFactory.getCurrentSession().get(Item.class, id);
    }

    @Override
    public List<Item> findByCategory(Long categoryId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Item WHERE category.id = :categoryId AND available = true", Item.class)
                .setParameter("categoryId", categoryId)
                .list();
    }

    @Override
    public List<Item> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Item", Item.class)
                .list();
    }

    @Override
    public void save(Item item) {
        sessionFactory.getCurrentSession().save(item);
    }

    @Override
    public void update(Item item) {
        sessionFactory.getCurrentSession().update(item);
    }

    @Override
    public void delete(Long id) {
        Item item = findById(id);
        if (item != null) {
            sessionFactory.getCurrentSession().delete(item);
        }
    }
}
