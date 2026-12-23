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
 * Distant Horizons side view of Sable's sub-level plot storage.
 * All queries are answered by Sable through reflection, so DH has no compile dependency on it.
 */
public interface ISableAccessor extends IModAccessor
{
	/** True when the chunk position lies in the sub-level plotyard of this level. */
	boolean isPlotChunk(ILevelWrapper levelWrapper, int chunkX, int chunkZ);
	
}
