/**
 * Represents the difficulty or maturity level of an adventure book.
 */
export enum BookLevel {
	EASY = 'EASY',
	MEDIUM = 'MEDIUM',
	HARD = 'HARD',
	NIGHTMARE = 'NIGHTMARE'
}

/**
 * Defines the health effect applied when an option consequence triggers.
 */
export enum ConsequenceType {
	LOSE_HEALTH = 'LOSE_HEALTH',
	GAIN_HEALTH = 'GAIN_HEALTH'
}

/**
 * Defines the structural role of a book section in the adventure graph.
 */
export enum SectionType {
	BEGIN = 'BEGIN',
	NODE = 'NODE',
	END = 'END'
}

/**
 * Defines application user roles and access levels.
 */
export enum UserType {
	ADMIN = 'ADMIN',
	GAMER = 'GAMER'
}

