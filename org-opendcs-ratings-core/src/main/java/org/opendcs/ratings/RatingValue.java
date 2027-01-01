/*
 * Copyright (c) 2021. Hydrologic Engineering Center (HEC).
 * United States Army Corps of Engineers
 * All Rights Reserved. HEC PROPRIETARY/CONFIDENTIAL.
 * Source may not be released without written approval from HEC
 *
 */

package org.opendcs.ratings;

import hec.lang.Observable;
import org.opendcs.ratings.io.RatingValueContainer;

import static hec.lang.Const.UNDEFINED_DOUBLE;

/**
 * Implements rating values for TableRating objects
 *
 * @author Mike Perryman
 */
public class RatingValue {

	/**
	 * The independent value
	 */
	protected double indValue;
	/**
	 * The dependent value - valid only if "depTable" is null
	 */
	protected double depValue;
	/**
	 * A note about the rating value - valid only if "depTable" is null
	 */
	protected String note = null;
	/**
	 * The dependent rating table if this is a non-leaf node of a multiple independent parameter rating
	 */
	protected TableRating depTable = null;
	/**
	 * Flag specifying whether this RatingValue has a dependent rating tabel
	 */
	protected boolean hasDepTable;

	static String format(double val) {
		boolean negative = val < 0;
		if (negative) val = Math.abs(val); 
		String s = String.format("%s", val);
		if (s.endsWith(".0")) {
			s = s.substring(0, s.length()-2);
		}
		else if (s.startsWith("0.")) {
			s = s.substring(1);
		}
		return negative ? "-" + s : s;
	}
	/**
	 * Public Constructor
	 * @param indValue The independent value
	 * @param depValue The dependent value
	 */
	public RatingValue(double indValue, double depValue) {
		this(indValue, depValue, null);
	}
	/**
	 * Public Constructor
	 * @param indValue The independent value
	 * @param depValue The dependent value
	 * @param note A note about the value pair
	 */
	public RatingValue(double indValue, double depValue, String note) {
		this.indValue = indValue;
		this.depValue = depValue;
		if (note != null && !note.isEmpty()) this.note = note;
		this.hasDepTable = false;
	}
	/**
	 * Public Constructor
	 * @param indValue The independent value
	 * @param depValues The dependent rating table
	 */
	public RatingValue(double indValue, TableRating depValues) {
		this.indValue = indValue;
		this.depTable = depValues;
		this.hasDepTable = true;
	}
	/**
	 * Public Constructor from RatingValueContainer object
	 * @param rvc The RatingValueContainer object to initialize from
	 * @throws RatingException on error
	 */
	public RatingValue(RatingValueContainer rvc) throws RatingException {
		indValue = rvc.indValue;
		if (rvc.depTable == null) {
			depValue = rvc.depValue;
			note = rvc.note;
			depTable = null;
			hasDepTable = false;
		}
		else {
			depValue = UNDEFINED_DOUBLE;
			note = null;
			depTable = new TableRating(rvc.depTable);
			hasDepTable = true;
		}
	}
	/**
	 * Retrieves the independent value
	 * @return The independent value
	 */
	public double getIndValue() {
		return indValue;
	}
	/**
	 * Sets the independent value
	 * @param indValue The new independent value
	 */
	public void setIndValue(double indValue) {
		this.indValue = indValue;
	}
	/**
	 * Retrieves the dependent values
	 * @return The dependent value
	 * @throws RatingException if this object has a dependent rating table
	 */
	public double getDepValue() throws RatingException {
		if (hasDepTable) throw new RatingException("RatingPoint has a dependent value set and not a dependent value.");
		return depValue;
	}
	/**
	 * Sets the dependent value
	 * @param depValue The new dependent value
	 */
	public void setDepValue(double depValue) {
		depTable = null;
		this.depValue = depValue;
	}
	/**
	 * Retrieves the note
	 * @return The note for the value pair
	 * @throws RatingException if this object has a dependent rating table
	 */
	public String getNote() throws RatingException {
		if (hasDepTable) throw new RatingException("No note is available because RatingPoint has a dependent table of values.");
		return note;
	}
	/**
	 * Sets the note
	 * @param note The new note
	 * @throws RatingException on error
	 */
	public void setNote(CharSequence note) throws RatingException {
		if (hasDepTable) throw new RatingException("Cannot set note because RatingPoint has a dependent table of values.");
		this.note = (String)note;
	}
	/**
	 * Retrieves whether the object has a note
	 * @return Whether the object has a note
	 */
	public boolean hasNote() {return note != null;}
	/**
	 * Retrieves whether the object has a dependent value
	 * @return Whether the object has a dependent value
	 */
	public boolean hasDepValue() {return !hasDepTable;}
	/**
	 * Retrieves whether the object has a dependent rating table
	 * @return Whether the object has a dependent rating table
	 */
	public boolean hasDepTable() {return hasDepTable;}
	/**
	 * Retrieves the dependent rating table
	 * @return The dependent rating table
	 * @throws RatingException if this object has a dependent value
	 */
	public TableRating getDepValues() throws RatingException {
		if (!hasDepTable) throw new RatingException("RatingPoint has a single dependent value.");
		return depTable;
	}
	/**
	 * Sets the dependent rating table
	 * @param depTable The new dependent rating table
	 * @throws RatingException on error
	 */
	public void setDepValues(TableRating depTable) throws RatingException {
		if (depTable == null) throw new RatingException("Cannot set dependent values to a null table.");
		this.depValue = UNDEFINED_DOUBLE;
		this.depTable = depTable;
	}
	/**
	 * Retrieves a RatingValueContainer for the object
	 * @return The RatingValueContainer 
	 */
	public RatingValueContainer getData() {
		RatingValueContainer rvc = new RatingValueContainer();
		rvc.indValue = indValue;
		rvc.depValue = depValue;
		rvc.note = note;
		rvc.depTable = depTable == null ? null : depTable.getData();
		return rvc;
	}
	/**
	 * Sets the objects data from a RatingValueContainer
	 * @param rvc The RatingValueContainer to set the object from  
	 * @throws RatingException on error
	 */
	public void setData(RatingValueContainer rvc) throws RatingException {
		indValue = rvc.indValue;
		if (rvc.depTable == null) {
			depValue = rvc.depValue;
			note = rvc.note;
			depTable = null;
			hasDepTable = false;
		}
		else {
			depValue = UNDEFINED_DOUBLE;
			note = null;
			depTable = new TableRating(rvc.depTable);
			hasDepTable = true;
		}
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		return obj == this || (obj != null && obj.getClass() == getClass() && getData().equals(((RatingValue)obj).getData()));
	}
	/* (non-Javadoc)
	 * @see org.opendcs.ratings.AbstractRating#hashCode()
	 */
	@Override
	public int hashCode() {
		return getClass().getName().hashCode() + getData().hashCode();
	}
}
