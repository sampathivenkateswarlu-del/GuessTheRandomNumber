package guessTheRandomNumber.main;

import java.io.*;
import java.util.*;

public class GuessTheRandomNumber {

	private static final Scanner scanner = new Scanner(System.in);
	private static final String HIGH_SCORE_FILE = "highscores.txt";
	private static final List<ScoreEntry> highScores = new ArrayList<>();

	public static void main(String[] args) {
		loadHighScores();
		boolean exit = false;

		while (!exit) {
			showMainMenu();
			int choice = readInt("> ");

			switch (choice) {
			case 1:
				playGame();
				break;
			case 2:
				showHighScores();
				break;
			case 3:
				System.out.println("Goodbye!");
				exit = true;
				break;
			default:
				System.out.println("Invalid choice. Try again.");
			}
		}

		saveHighScores();
	}

	// MENU
	private static void showMainMenu() {
		System.out.println("\n==============================");
		System.out.println("    GUESS THE NUMBER GAME    ");
		System.out.println("==============================");
		System.out.println("1. Play Game");
		System.out.println("2. View High Scores");
		System.out.println("3. Exit");
		System.out.print("Choose an option: ");
	}

	// GAME
	private static void playGame() {
		int[] params = chooseDifficulty();
		int min = params[0];
		int max = params[1];
		int maxAttempts = params[2];

		int target = generateTarget(min, max);
		int attemptsUsed = 0;
		boolean won = false;

		System.out.println("\nI have chosen a number between " + min + " and " + max + ".");
		if (maxAttempts > 0) {
			System.out.println("You have " + maxAttempts + " attempts.");
		}

		while (true) {
			System.out.print("\nEnter your guess: ");
			int guess = readInt("");

			if (guess < min || guess > max) {
				System.out.println("Guess must be between " + min + " and " + max + ".");
				continue;
			}

			attemptsUsed++;

			if (guess == target) {
				System.out.println("🎉 Correct! You guessed it in " + attemptsUsed + " attempts.");
				won = true;
				break;
			} else if (guess < target) {
				System.out.println("Too low!");
			} else {
				System.out.println("Too high!");
			}

			if (maxAttempts > 0) {
				int attemptsLeft = maxAttempts - attemptsUsed;
				if (attemptsLeft <= 0) {
					break;
				}
				System.out.println("Attempts left: " + attemptsLeft);
			}
		}

		if (!won) {
			System.out.println("\nYou ran out of attempts!");
			System.out.println("The correct number was: " + target);
		}

		int score = calculateScore(won, attemptsUsed, maxAttempts, min, max);
		System.out.println("Your Score: " + score);

		if (won) {
			System.out.print("Save score? (Y/N): ");
			if (scanner.next().equalsIgnoreCase("Y")) {
				System.out.print("Enter your name: ");
				String name = scanner.next();
				updateHighScores(name, score);
			}
		}
	}

	// DIFFICULTY
	private static int[] chooseDifficulty() {
		System.out.println("\nChoose difficulty:");
		System.out.println("1. Easy (1–10, 5 attempts)");
		System.out.println("2. Medium (1–100, 10 attempts)");
		System.out.println("3. Hard (1–1000, 15 attempts)");
		System.out.println("4. Custom");
		System.out.print("> ");

		int choice = readInt("");

		switch (choice) {
		case 1:
			return new int[] { 1, 10, 5 };
		case 2:
			return new int[] { 1, 100, 10 };
		case 3:
			return new int[] { 1, 1000, 15 };
		case 4:
			System.out.print("Enter minimum number: ");
			int min = readInt("");
			System.out.print("Enter maximum number: ");
			int max = readInt("");
			System.out.print("Enter max attempts (0 = unlimited): ");
			int attempts = readInt("");
			return new int[] { min, max, attempts };
		default:
			System.out.println("Invalid choice. Using Medium difficulty.");
			return new int[] { 1, 100, 10 };
		}
	}

	// RANDOM
	private static int generateTarget(int min, int max) {
		return new Random().nextInt(max - min + 1) + min;
	}

	// SCORING
	private static int calculateScore(boolean won, int attemptsUsed, int maxAttempts, int min, int max) {
		if (!won)
			return 0;

		int rangeSize = (max - min + 1);
		double difficultyFactor = Math.max(rangeSize / 10.0, 1);
		int attemptPenalty = attemptsUsed * 50;
		int base = 1000;

		int score = (int) ((base / difficultyFactor) - attemptPenalty);
		return Math.max(score, 0);
	}

	// HIGHSCORE SYSTEM
	private static void updateHighScores(String name, int score) {
		highScores.add(new ScoreEntry(name, score, new Date()));
		highScores.sort((a, b) -> b.score - a.score);

		if (highScores.size() > 10) {
			highScores.remove(highScores.size() - 1);
		}

		System.out.println("Score saved!");
	}

	private static void showHighScores() {
		System.out.println("\n----- HIGH SCORES -----");

		if (highScores.isEmpty()) {
			System.out.println("No scores yet.");
			return;
		}

		for (ScoreEntry entry : highScores) {
			System.out.println(entry.name + " - " + entry.score + " (" + entry.date + ")");
		}
	}

	private static void saveHighScores() {
		try (PrintWriter writer = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {
			for (ScoreEntry s : highScores) {
				writer.println(s.name + "," + s.score + "," + s.date.getTime());
			}
		} catch (IOException e) {
			System.out.println("Error saving high scores.");
		}
	}

	private static void loadHighScores() {
		File file = new File(HIGH_SCORE_FILE);
		if (!file.exists())
			return;

		try (Scanner fileScanner = new Scanner(file)) {
			while (fileScanner.hasNextLine()) {
				String[] parts = fileScanner.nextLine().split(",");
				String name = parts[0];
				int score = Integer.parseInt(parts[1]);
				long time = Long.parseLong(parts[2]);
				highScores.add(new ScoreEntry(name, score, new Date(time)));
			}
		} catch (Exception e) {
			System.out.println("Error loading high scores. Starting fresh.");
		}
	}

	// INPUT HANDLING
	private static int readInt(String prompt) {
		while (true) {
			try {
				if (!prompt.isEmpty())
					System.out.print(prompt);
				return Integer.parseInt(scanner.next());
			} catch (NumberFormatException e) {
				System.out.print("Invalid number. Try again: ");
			}
		}
	}

	// DATA CLASS
	static class ScoreEntry {
		String name;
		int score;
		Date date;

		ScoreEntry(String name, int score, Date date) {
			this.name = name;
			this.score = score;
			this.date = date;
		}
	}
}
