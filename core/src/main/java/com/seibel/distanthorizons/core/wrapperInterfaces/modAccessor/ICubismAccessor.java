/*
 *    This file is part of the Distant Horizons mod
 *    licensed under the GNU LGPL v3 License.
 *
 *    Copyright (C) 2020 James Seibel
 *
 *    This program is free software: you can redistribute it and/or modify
 *    it under the terms of the GNU Lesser General Public License as published by
 *    the Free Software Foundation, version 3.
 *
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU Lesser General Public License for more details.
 *
 *    You should have received a copy of the GNU Lesser General Public License
 *    along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;

/**
 * Distant Horizons side view of Cubism's cube world layout.
 * All queries are answered by Cubism through reflection, so DH has no compile dependency on it.
 */
public interface ICubismAccessor extends IModAccessor
{
	/** True when the level is generated with Cubism's six-face cube layout. */
	boolean isCubeLevel(ILevelWrapper levelWrapper);
	
	/** Face index (0 to 5) of the face region that holds the block column, or -1 if not on a face or not a cube level. */
	int getFaceAtBlock(ILevelWrapper levelWrapper, int blockX, int blockZ);
	
	/**
	 * True for a chunk of a cube level that holds no face terrain: it lies in the space region
	 * or touches no face wedge. DH must not store or render LODs for it.
	 */
	boolean isNonTerrainChunk(ILevelWrapper levelWrapper, int chunkX, int chunkZ);
	
	/** Ground storage Y of the cube faces (Cubism surfaceY). */
	int getSurfaceY(ILevelWrapper levelWrapper);
	
	/**
	 * True when a storage block lies inside the wedge of the given face, i.e. Cubism's owner face of that
	 * block is {@code face}. Blocks outside the wedge are aliases of another face.
	 */
	boolean isBlockInFaceWedge(ILevelWrapper levelWrapper, int face, int blockX, int blockY, int blockZ);
	
	/** True when two different, non-opposite faces meet at an edge. */
	boolean sharesSeam(ILevelWrapper levelWrapper, int face, int otherFace);
	
	/**
	 * Rigid motion from storage face {@code fromFace} to {@code toFace} as Cubism's
	 * 12 value row-major rotation + translation array, or null when unavailable.
	 */
	int[] getSeamMotion(ILevelWrapper levelWrapper, int fromFace, int toFace);
	
}
