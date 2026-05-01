import java.util.*;

/**
 * This runnable executes a sort algorithm.
 * When two elements are compared, the algorithm
 * pauses and updates a panel.
 */
public class SortPrep {
   private Double[] values;
   private ArrayComponent panel;
   private static final int DELAY = 100;

   /**
    * Constructs the sorter.
    * 
    * @param values the array to sort
    * @param panel  the panel for displaying the array
    */
   public SortPrep(Double[] values, ArrayComponent panel) {
      this.values = values;
      this.panel = panel;
   }

   // This is the code that is run by (any) thread instance that has had
   // an instance of Sorter passed to it. See AnimationTester.java
   public void prepareToSort() {
      // Define and instantiate a comparator for Doubles.
      // Comparator is a 'funtional interface' provided by Java that
      // has default methods that can be overridden. A Functional Interface
      // can be thought of a group of methods that are not associated
      // with any class
      Comparator<Double> comp = new Comparator<Double>() {
         public int compare(Double d1, Double d2) {
            // Draw the bars with the current sorting of the arrays
            // and fill the ones whose values match d1 and d2.
            panel.setValues(values, d1, d2);
            // -- We want to slow down the computation so that the user can watch and follow
            // the sorting in the
            // -- animation. So this code puts 'my' thread to sleep for a while (DELAY)
            // Use Thread.sleep() to put my thread to sleep for a while. When the sleep
            // finishes because my
            // thread gets an interrupt, catch the interrupt and stop whatever thread is
            // currently running
            // (via yet another interrupt) and then I resume execution when I am rescheduled
            // (ie: the OS runs me again).
            try {
               Thread.sleep(DELAY);
            } catch (InterruptedException exception) {
               Thread.currentThread().interrupt();
            }
            // Here we are defining what the comparison does which is the
            // standard way Doubles are compared and ordered. This

            // Return 0 if d1 and d2 are equal.
            // negative integer if d1 is less than d2
            // positive integer if d2 is greater than d2
            return (d1).compareTo(d2);
         }
      };
      int n = values.length;
      int q = n / 4;
      int rem = n % 4;

      int[] start = new int[4];
      int[] end = new int[4];
      int idx = 0;
      for (int i = 0; i < 4; i++) {
         int size = q + (i < rem ? 1 : 0);
         start[i] = idx;
         end[i] = idx + size - 1;
         idx += size;
      }

      java.util.List<Thread> threads = new java.util.ArrayList<>();
      java.util.List<int[]> ranges = new java.util.ArrayList<>();
      String[] names = new String[] { "1st Quarter", "2nd Quarter", "3rd Quarter", "4th Quarter" };
      for (int i = 0; i < 4; i++) {
         if (start[i] <= end[i]) {
            Runnable r = new MergeSorter(values, start[i], end[i], comp);
            Thread t = new Thread(r, names[i]);
            threads.add(t);
            ranges.add(new int[] { start[i], end[i] });
            t.start();
         }
      }

      try {
         // No-op in try; ensure finally executes to wait for threads and merge
      } finally {
         // Wait for all started threads to finish using join(), retrying if interrupted
         for (Thread t : threads) {
            while (true) {
               try {
                  t.join();
                  break;
               } catch (InterruptedException ie) {
                  System.out.println("Interrupted while joining " + t.getName() + ": " + ie);
                  // retry joining until the thread finishes
               }
            }
         }

         // Merge adjacent non-empty ranges until we have one final range
         while (ranges.size() > 1) {
            int[] left = ranges.get(0);
            int[] right = ranges.get(1);
            MergeSorter.merge(values, left[0], left[1], right[1], comp);
            // update merged range
            left[1] = right[1];
            ranges.remove(1);
            panel.setValues(values, null, null);
            try {
               Thread.sleep(DELAY);
            } catch (InterruptedException ie) {
               Thread.currentThread().interrupt();
            }
         }
         // Final draw with no marked elements
         panel.setValues(values, null, null);
      }
   }

}
