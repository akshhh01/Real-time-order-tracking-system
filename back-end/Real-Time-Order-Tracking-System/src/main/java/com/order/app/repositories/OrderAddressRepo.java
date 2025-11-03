package com.order.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.Address;
import com.order.app.model.User;
import java.util.List;


public interface OrderAddressRepo extends JpaRepository<Address, Long>{
	
	List<Address> findByUser(User user);

}
