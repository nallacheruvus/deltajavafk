package co.sa.kl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import co.sa.dbut.DbUtilsCls;
import co.sa.mods.RegAddView;

public class MyCompFut {
	public static void main(String[] args) throws InterruptedException, ExecutionException {
		CompletableFuture<Integer> compA=CompletableFuture.supplyAsync(()->10/0)
				.exceptionally(ex->0);
		System.out.println(compA.get());
		String aa=null;
		CompletableFuture<String> compB=CompletableFuture.supplyAsync(()->aa.toUpperCase())
				.exceptionally(ex->"Returning the upper case of null string");
		System.out.println(compB.get());
	}


	private static void methCombFuts() throws InterruptedException, ExecutionException {
		List<RegAddView> li=(new DbUtilsCls()).retRegAd();
		Supplier<List<String>> supReg=()->{
			return li.stream().map(n->n.name()).collect(Collectors.toList());
		};
		Supplier<List<String>> supRega=()->{
			return li.stream().map(n->n.address()).collect(Collectors.toList());
		};
		CompletableFuture<List<String>> compA=CompletableFuture.supplyAsync(supReg);
		CompletableFuture<List<String>> compB=CompletableFuture.supplyAsync(supRega);
//		combLists(List.of("a","b"), List.of("p","q")).stream().forEach(System.out::println);
		BiFunction<List<String>, List<String>, List<String>> bif=(a,b)->{
			return combLists(a, b);
		};
		CompletableFuture<List<String>> compCombo=compA.thenCombine(compB, bif);
		List<String> liNew=compCombo.get();
		liNew.stream().forEach(System.out::println);
	}

	
	private static List<String> combLists(List<String> a,List<String> b){
		List<String> c=new ArrayList<String>(a);
//		for (int i = 0; i < a.size(); i++) {
//			c.add(b.get(i));
//		}
		b.stream().forEach(n->{
			c.add(n);
		});
		return c;
	}
	
	
	private static void methCombA(CompletableFuture<List<String>> compA, CompletableFuture<List<String>> compB)
			throws InterruptedException, ExecutionException {
		CompletableFuture<List<Object[]>> compoComp=compA.thenCombine(compB, (a,b)->{
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return List.of(a.toArray(),b.toArray());//boxing
		});
		List<Object[]> lia=compoComp
				.get();
		System.out.println("*".repeat(50));
		Arrays.asList(lia.get(0)).stream().forEach(System.out::println);//unboxing
		System.out.println("*".repeat(50));
		Arrays.asList(lia.get(1)).stream().forEach(System.out::println);//unboxing
	}

	private static void methCombFut() throws InterruptedException, ExecutionException {
		Supplier<String> supa=()->"Hello there hows life";
		Supplier<String> supb=()->"Iam fine how are you by the way?";
		CompletableFuture<String> compa=CompletableFuture.supplyAsync(supa);
		CompletableFuture<String> compb=CompletableFuture.supplyAsync(supb);
		//Composing completable futures
		CompletableFuture<String> myCombFuture=compa.thenCombine(compb, (a,b)->{
			System.out.println(a);
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			System.out.println(b);
			return a+" "+b;
		});
		System.out.println(myCombFuture.get());
	}

	private static void methAdv() throws InterruptedException, ExecutionException {
		List<RegAddView> li=(new DbUtilsCls()).retRegAd();
		Supplier<List<RegAddView>> regAddViewSup=()->{
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return li;
		};
		CompletableFuture<List<RegAddView>> cmp=CompletableFuture.supplyAsync(regAddViewSup);
		List<RegAddView> lia=cmp.get();
		//slow
		lia.parallelStream().forEachOrdered(new Consumer<RegAddView>() {
			@Override
			public void accept(RegAddView t) {
				System.out.println(t.toString());
			}
		});
		System.out.println("*".repeat(50));
		lia.parallelStream().forEach(n->{
			System.out.println(n.toString());
		});
	}

	private static void methBas() throws InterruptedException, ExecutionException {
		CompletableFuture<String> helpFuture=CompletableFuture.supplyAsync(()->"Hello there");
		System.out.println(helpFuture.get());
		Supplier<String> mySup=()->{
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			return "Welcome to Async world";
		};
		CompletableFuture<String> helpFuturea=CompletableFuture.supplyAsync(mySup);
		System.out.println(helpFuturea.get());
	}
}
