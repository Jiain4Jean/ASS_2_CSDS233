//import classes for store words in dictionary
import java.io.File;
import java.util.Scanner;
import java.io.FileNotFoundException;
import java.util.HashSet;
//import classes for setup data structure 
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Stack;

import java.util.NoSuchElementException;

public class WordLadder{
    //instance for setup dictionary/data
    private final File file = new File("words.txt");
    private Scanner scanner;
    private final HashSet<String> wordSet = new HashSet<>();
    //instance for data structure, implement queue by linkedlist
    private Queue<Stack> queue = new LinkedList<Stack>();
    private Stack<String> storedStack; 
    //isnatnce for sture used word, avoiding infinit ladder
    private final ArrayList<String> usedWords = new ArrayList<String>();
    //store initial and ending words
    private String endingWord;
    private String startWord;
    //store the found ladder between start and ending words
    private Stack<String> ladder; 
    //scanner to get users interaction with the program
    public static Scanner userAction = new Scanner(System.in); 

    /***method to store the words in textFile into Hashset, set up our dictionary for word ladder */ 
    private void storeData(){
        try {
            scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                wordSet.add(scanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
        }
    }

    /**
     * method that generate all 5 letter words that one letter different than the input word, the generated words must be inside the dictionary
     * @param input the target word we looking to find other words one letter different than it
     * @return ArrayList contain all avaliable words 
    */
    private ArrayList<String> generateWords(String input){
        //make a wordsList that store all matched words and return at the end of the method
        ArrayList<String> wordsList = new ArrayList<>();
        //loop from zero to five because we only have 5 letter in every word
        for(int i = 0; i < 5; i++){
            //every time when we replace letter in one index, we get the original word -> ensure only change the that index
            //for each loop, replace one letter in i index of the character. 
            char[] newWordChar = input.toCharArray();
            for(char k = 'a'; k <= 'z'; k++){
                //replace the letter in that index from a to z
                newWordChar[i] = k;
                //convert newWord into String for comparison
                String newWord = new String(newWordChar);
                //check if the newWord is contain in the set and the new word must not be the same as input
                if(wordSet.contains(newWord) &&  !(this.getUsedWords().contains(newWord))){
                    wordsList.add(newWord);
                }
            }
        }
        return wordsList;
    }

    /**
     * method that set up the word ladder by store staring and ending words, and set up Stack and Queue data structure  
     * @param startingWord the staringWord
     * @param endingWord the endingWord
     */
    public void start(String startingWord, String endingWord){
        this.setStartWord(startWord);//record the staringword
        this.setStoredStack(new Stack<String>());
        this.getStoredStack().push(startingWord);//push the word into stack
        this.getUsedWords().add(startingWord);
        //store that stack into the queue
        this.getQueue().add(getStoredStack());
        //set the ending words
        this.setEndingWord(endingWord);
    }

    /*** method operation that will take one stack out of Queue, copy the stack, 
     * for each copy push one new generated word and store back to the Queue*/
    public void operation(){
        //dequeue the front-stack from queue
        this.setStoredStack(this.getQueue().remove());
        Stack<String> copyStack;
        //get the ArrayList of string that contains all the avaliable ladder words of the top word of the stack. 
        ArrayList<String> ladderWordList = this.generateWords(this.getStoredStack().peek());
        //for each iteration, make a copy of stack, push one ladder word into sopied stack, put stack into queue
        for(int i = 0; i < ladderWordList.size(); i++){
            copyStack = this.copyStack();//make a copy of the stack
            copyStack.push(ladderWordList.get(i));//push ladder word to copied stack

            //check if we found the ladder, if yes, save it as ladder
            if(isLadder(copyStack)){
                this.setLadder(copyStack);
            }
            else{//else store the stack into queue
                //store the used ladder words in the usedWords list
                this.getUsedWords().add(ladderWordList.get(i));
                //enqueue the stack into queue
                this.getQueue().add(copyStack);
            }
        }
    }

    /***method to determine whethere we had formed a wordLadder between staring-word and ending word
     * @param stack the stack we use for check whethere it is the ladder 
     * @return boolean to determine whethere the top element of this stack is the endingWord
     */
    private boolean isLadder(Stack<String> stack){
        return stack.peek().equals(this.getEndingWord()); 
    }

    /**
     * method to find next different ladder between start and ending word
     */
    public void nextLadder(){
        //when we try to find next ladder, clear the old one
        this.setLadder(null);
        while(getLadder() == null){
                operation();
        }
    }

    /***
     * helper method copy the stack that used only inside the operation method
     * method that copy the content inside StoredStack and return it in a new address
     * @return Stack that contain same content as storedStack
     */
    private Stack<String> copyStack(){
        //two copy been made inside
        Stack<String> copy = new Stack<>();
        Stack<String> copy2 = new Stack<>();
        //opposite stack because stack is first in last out structure
        Stack<String> oppositeStack = new Stack<>();
        //copy all content but in opposite sequence
        while(!this.getStoredStack().empty()){
            oppositeStack.push(this.getStoredStack().pop());
        }
        //reverse the content and copy into return stack
        while(!oppositeStack.empty()){
            copy.push(oppositeStack.peek());
            copy2.push(oppositeStack.pop());
        }
        this.setStoredStack(copy2);//make second copy to be storedStack, because we had take out all content inside the original stack
        return copy;//return first copy
    }

    public static void main(String[] args) {
            Scanner userAction = new Scanner(System.in);
            WordLadder w = new WordLadder();
            w.storeData();
            while (true) {
                System.out.println("\n===== Word Ladder Generator (only for words with 5 letters)=====");
                System.out.println("Enter Q to Quit");
                System.out.print("Enter start word: ");
                String option = userAction.nextLine();
                String start;
                String end;
                //if use type in Q, exist the program
                if ("Q".equalsIgnoreCase(option)) {
                    System.out.println("Program exited.");
                    break;
                }
                //while user didn't type in valid word, keep asking them to type in one
                while(option.length() != 5 || !w.getWordSet().contains(option)){
                    System.out.print("Plase Enter valid words: ");
                    option = userAction.nextLine();
                }
                start = option;

                System.out.print("Enter ending word: ");
                option = userAction.nextLine();
                //while user didn't type in valid word, keep asking them to type in one
                while(option.length() != 5 || !w.getWordSet().contains(option)){
                    System.out.print("Plase Enter valid words: ");
                    option = userAction.nextLine();
                }
                //while start word and end word is the same, ask user type if new word and the end word been detected was same as 
                while(start.equals(option)){
                    System.out.print("The ending word is the same as starting word, Please enter valid word: ");
                    option = userAction.nextLine();
                }
                end = option;

                //call start method after we get valid words
                w.start(start, end);
                //eep calling the operation method until we found the ladder
                while (w.getLadder() == null || w.getLadder().empty()) {
                    w.operation();
                }

                //below while loop for print out the ladder
                System.out.println(" We found the word ladder:");
                    while (!w.getLadder().empty()) {
                        System.out.println(w.getLadder().pop());
                    }
                //below line for ask whether to continue find new word ladder 
                System.out.println("Would you like to check if there is another word Ladder between " + start + " and " + end + "?");
                System.out.println("Y/N");
                option = userAction.nextLine();
                //below while loop for print out the other ladder and keep asking continue finding next ladder or not
                while(option.equals("Y")){
                    try {
                        w.nextLadder();
                    } catch (NoSuchElementException e) {
                        System.out.println("There was No other different word ladder found between '" + start + "' and '" + end + "'.");
                        break;
                    } 
                    System.out.println("Next Ladder is: ");
                    try {
                        while(!w.getLadder().empty())
                        System.out.println(w.getLadder().pop());
                    }catch (NullPointerException e1){
                        System.out.println("No word ladder found between '" + start + "' and '" + end + "'.");
                        w.getUsedWords().clear();
                        break;
                    }
                    System.out.println("Would you like to check if there is another word Ladder between " + start + " and " + end + "?");
                    System.out.println("Y/N");
                    option = userAction.nextLine();
                }
                //clean all the things at the end
                w.getUsedWords().clear();
                w.getQueue().clear();
            }
            userAction.close();
        }

    /** getter method for Queue
     * @return the address of Queue in this class
     */
    private Queue<Stack> getQueue() {
        return this.queue;
    }

    /** setter method for staring word
     * @param startWord
     */
    private void setStartWord(String startWord) {
        this.startWord = startWord;
    }

    /**getter method for endingword
     * @return string represent the ending word
     */
    private String getEndingWord() {
        return endingWord;
    }

    /**setter method for ending word
     * @param endingWord teh ending we intend to set
     */
    private void setEndingWord(String endingWord) {
        this.endingWord = endingWord;
    }

    /** getter method for storedStack
     * @return address of the storedStack
     */
    private Stack<String> getStoredStack() {
        return storedStack;
    }

    /** setter method for StoredStack
     * @param storedStack the Stack of String we intend to set as the storedStack
     */
    private void setStoredStack(Stack<String> storedStack) {
        this.storedStack = storedStack;
    }

    /** getter method for usedWords List 
     * @return ArrayList of String that contain all the usedWords throughout the operation
     */
    private  ArrayList<String> getUsedWords() {
        return usedWords;
    }

    /** setter method for ladder 
     * @param ladder that represent the ladder between start and ending word
     */
    private void setLadder(Stack<String> ladder) {
        this.ladder = ladder;
    }

    /** getter method for ladder 
     * @return Stack of String that represent the ladder between start and ending word
     */
    private Stack<String> getLadder() {
        return ladder;
    }

    /**
     * getter method for WordSet
     * @return the HashSet of string that contains all the words as dictionary of this wordLadder
     */
    public HashSet<String> getWordSet() {
        return wordSet;
    }
}
