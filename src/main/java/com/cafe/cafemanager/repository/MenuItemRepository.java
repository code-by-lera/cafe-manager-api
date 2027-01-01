package com.cafe.cafemanager.repository;

import com.cafe.cafemanager.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    //List<MenuItem> findByAvailableTrueOrderByCategoryAscNameAsc();
    //List<MenuItem> findByCategoryIgnoreCaseAndAvailableTrue(String category);
    //List<MenuItem> findByIdIn(Collection<Long> ids);
}
