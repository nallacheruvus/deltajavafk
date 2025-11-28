package co.sa.cls;

import java.util.List;



public class ClsMain {
	@SuppressWarnings("preview")
	public static void main(String[] args) throws InterruptedException {
		Runnable task=()->{
			List.of(1, 2,3,44,55,6,7,7,88,99).stream().forEach(ClsMain::prnRoot);
		};
		//Stack Chunk Object=Heap
		Thread.startVirtualThread(task);
//		Thread.ofVirtual().start(task);
		System.out.println("*".repeat(50));
		var myThr= Thread.ofVirtual().unstarted(task);
		myThr.start();
		Thread.sleep(5000);
	}
	
	private static void prnRoot(int i) {
		System.out.println("Sqrt("+i+")="+Math.sqrt(i));
	}
}
