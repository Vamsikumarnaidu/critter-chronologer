package com.udacity.jdnd.course3.critter.service;

import com.udacity.jdnd.course3.critter.entity.Customer;
import com.udacity.jdnd.course3.critter.entity.Pet;
import com.udacity.jdnd.course3.critter.exception.ResourceNotFoundException;
import com.udacity.jdnd.course3.critter.repository.CustomerRepository;
import com.udacity.jdnd.course3.critter.repository.PetRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class PetService {
    private final PetRepository petRepository;
    private final CustomerRepository customerRepository;

    public PetService(PetRepository petRepository, CustomerRepository customerRepository) {
        this.petRepository = petRepository;
        this.customerRepository = customerRepository;
    }

    public Pet savePet(Pet pet, long ownerId) {
        Customer owner = getCustomerOrThrow(ownerId);
        owner.addPet(pet);
        return petRepository.save(pet);
    }

    public Pet getPet(long petId) {
        return petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("No pet exists with id " + petId));
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public List<Pet> getPetsByOwner(long ownerId) {
        if (!customerRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("No customer exists with id " + ownerId);
        }
        return petRepository.findByOwnerId(ownerId);
    }

    private Customer getCustomerOrThrow(long ownerId) {
        return customerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("No customer exists with id " + ownerId));
    }
}





