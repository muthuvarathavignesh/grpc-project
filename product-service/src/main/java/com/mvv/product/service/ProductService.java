package com.mvv.product.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.grpc.server.service.GrpcService;

import com.mvv.product.grpc.GetProductRequest;
import com.mvv.product.grpc.Product;
import com.mvv.product.grpc.ProductServiceGrpc;
import com.mvv.product.repository.ProductRepository;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;

@GrpcService
public class ProductService extends ProductServiceGrpc.ProductServiceImplBase {

	@Autowired
	private ProductRepository productRepository;

	@Override
	public void getProduct(GetProductRequest request, StreamObserver<Product> responseObserver) {

		com.mvv.product.model.Product productEntity = productRepository.findById((long) request.getId())
				.orElseThrow(() -> Status.NOT_FOUND.withDescription("Product not found").asRuntimeException());

		Product grpcProduct = Product.newBuilder().setId(productEntity.getId().intValue())
				.setName(productEntity.getName()).setDescription(productEntity.getDescription())
				.setPrice(productEntity.getPrice().doubleValue()).setStatus(productEntity.getStatus())
				.setCount(productEntity.getCount()).build();

		responseObserver.onNext(grpcProduct);
		responseObserver.onCompleted();
	}

	@Override
	public void getProductStream(
	        GetProductRequest request,
	        StreamObserver<Product> responseObserver) {

	    ServerCallStreamObserver<Product> serverObserver =
	            (ServerCallStreamObserver<Product>) responseObserver;

	    serverObserver.setOnCancelHandler(() ->
	            System.out.println("Client cancelled the stream"));

	    int page = 0;
	    int size = 5;

	    int count =0;
	    try {
	        while (true) {

	            if (serverObserver.isCancelled()) {
	                System.out.println("Stopping stream due to cancellation");
	                return;
	            }

	            Page<com.mvv.product.model.Product> pageData =
	                    productRepository.findAll(PageRequest.of(page++, size));

	            if (!pageData.hasContent()) {
	                break;
	            }

	            System.out.println("Size :" + pageData.getSize());
	            count = count + pageData.getSize();
	            for (com.mvv.product.model.Product entity : pageData.getContent()) {

	                if (serverObserver.isCancelled()) {
	                    System.out.println("Stopping stream due to cancellation");
	                    System.out.println("Total products sent: " + count);
	                    return;
	                }

	                serverObserver.onNext(mapToGrpc(entity));
	            }
	        }

	        serverObserver.onCompleted();

	    } catch (Exception ex) {
	        serverObserver.onError(
	                Status.INTERNAL
	                        .withDescription("Failed to stream products")
	                        .withCause(ex)
	                        .asRuntimeException());
	    }
	}


	private Product mapToGrpc(com.mvv.product.model.Product entity) {
		return Product.newBuilder().setId(entity.getId().intValue()).setName(entity.getName())
				.setDescription(entity.getDescription()).setPrice(entity.getPrice().doubleValue())
				.setStatus(entity.getStatus()).setCount(entity.getCount()).build();
	}

}
