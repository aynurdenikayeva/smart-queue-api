package com.smartqueue.api.service;

import com.smartqueue.api.dto.QueueRequest;
import com.smartqueue.api.dto.QueueResponse;
import com.smartqueue.api.entity.QueueCustomer;
import com.smartqueue.api.enums.QueueStatus;
import com.smartqueue.api.repository.QueueRepository;
import com.smartqueue.api.exception.CustomerNotFoundException;
import com.smartqueue.api.exception.InvalidQueueOperationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QueueService {

    private final QueueRepository queueRepository;

    public QueueService(QueueRepository queueRepository) {
        this.queueRepository = queueRepository;
    }
    @Transactional
    public QueueResponse addCustomer(QueueRequest request) {

        QueueCustomer customer =
                new QueueCustomer(request.getName().trim());

        QueueCustomer savedCustomer =
                queueRepository.save(customer);

        long customersBefore = queueRepository.countCustomersBefore(
                QueueStatus.WAITING,
                savedCustomer.getCreatedAt(),
                savedCustomer.getId()
        );

        return convertToResponse(savedCustomer, (int) customersBefore + 1);
    }
    @Transactional(readOnly = true)
    public List<QueueResponse> getAllWaitingCustomers() {

        List<QueueCustomer> customers =
                queueRepository.findByStatusOrderByCreatedAtAscIdAsc(
                        QueueStatus.WAITING
                );

        return java.util.stream.IntStream.range(0, customers.size())
                .mapToObj(index -> convertToResponse(
                        customers.get(index),
                        index + 1
                ))
                .toList();
    }
    @Transactional(readOnly = true)
    public QueueResponse getCustomerById(Long id) {

        QueueCustomer customer = queueRepository.findById(id)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with id: " + id
                        )
                );

        Integer position = null;

        if (customer.getStatus() == QueueStatus.WAITING) {

            long customersBefore =
                    queueRepository.countCustomersBefore(
                            QueueStatus.WAITING,
                            customer.getCreatedAt(),
                            customer.getId()
                    );

            position = (int) customersBefore + 1;
        }

        return convertToResponse(customer, position);
    }
    @Transactional
    public QueueResponse callNextCustomer() {

        QueueCustomer customer =
                queueRepository.findNextCustomerForUpdate()
                        .orElseThrow(() ->
                                new InvalidQueueOperationException(
                                        "There are no waiting customers"
                                )
                        );

        customer.setStatus(QueueStatus.SERVING);

        QueueCustomer updatedCustomer =
                queueRepository.save(customer);

        return convertToResponse(updatedCustomer, null);
    }
    @Transactional
    public void removeCustomer(Long id) {

        QueueCustomer customer = queueRepository.findById(id)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with id: " + id
                        )
                );

        if (customer.getStatus() != QueueStatus.WAITING) {
            throw new InvalidQueueOperationException(
                    "Only waiting customers can be removed"
            );
        }

        queueRepository.delete(customer);
    }
    private QueueResponse convertToResponse(
            QueueCustomer customer,
            Integer position
    ) {

        return new QueueResponse(
                customer.getId(),
                customer.getName(),
                customer.getCreatedAt(),
                customer.getStatus(),
                position
        );
    }
}
