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

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Supplier;

public abstract class AbstractImmersivePortalsAccessor implements IImmersivePortalsAccessor
{
	private static final DhLogger LOGGER = new DhLoggerBuilder().build();
	
	private static MethodHandle isRenderingMethodHandle;
	
	
	
	//=============//
	// constructor //
	//=============//
	//region
	
	public AbstractImmersivePortalsAccessor() 
	{
		LOGGER.info("Immersive Portals detected: some DH features will be disabled or may only partially function.");
		
		BeforeRenderEvent event = new BeforeRenderEvent(this);
		DhApi.events.bind(DhApiBeforeRenderEvent.class, event); 
	}
	
	//endregion
	
	
	
	//=====================//
	// reflection handling //
	//=====================//
	//region
	
	private static Class<?> getPortalRenderingClass()
	{
		try
		{
			return Class.forName("qouteall.imm_ptl.core.render.context_management.PortalRendering");
		}
		catch (ClassNotFoundException first)
		{
			try
			{
				return Class.forName("com.qouteall.immersive_portals.render.context_management.PortalRendering"); // 1.16
			}
			catch (ClassNotFoundException second)
			{
				RuntimeException err = new RuntimeException(first);
				err.addSuppressed(second);
				throw err;
			}
		}
	}
	
	//endregion
	
	
	
	//===========//
	// overrides //
	//===========//
	//region
	
	@Override
	public String getModName() { return "Immersive Portals"; }
	
	@Override
	public boolean isRenderingPortal()
	{
		try
		{
			if (isRenderingMethodHandle == null)
			{
				isRenderingMethodHandle = MethodHandles.lookup().findStatic(
					getPortalRenderingClass(),
					"isRendering", MethodType.methodType(Boolean.TYPE)
				);
			}
			
			if ((boolean) isRenderingMethodHandle.invoke())
			{
				return true;
			}
		}
		catch (Throwable e)
		{
			throw new RuntimeException(e);
		}
		
		// The 26.4 portal view renderer keeps its own view flag. It is read reflectively so
		// the DH build works with both the old and the new Immersive Portals renderer.
		return isRenderingPortalViewsInternal();
	}
	
	private static Method portalViewCheckMethod = null;
	private static boolean portalViewCheckInitialized = false;
	
	@Override
	public boolean isRenderingPortalViews() { return isRenderingPortalViewsInternal(); }
	
	/** Static form used by the projection matrix capture hook. */
	public static boolean isRenderingPortalViewsStatic() { return isRenderingPortalViewsInternal(); }
	
	private static boolean isRenderingPortalViewsInternal()
	{
		if (!portalViewCheckInitialized)
		{
			portalViewCheckInitialized = true;
			try
			{
				Class<?> portalViewRenderer = Class.forName("qouteall.imm_ptl.core.render.portalview.PortalViewRenderer");
				portalViewCheckMethod = portalViewRenderer.getMethod("isRenderingViews");
			}
			catch (Throwable ignored)
			{
				portalViewCheckMethod = null;
			}
		}
		
		if (portalViewCheckMethod == null)
		{
			return false;
		}
		try
		{
			return (boolean) portalViewCheckMethod.invoke(null);
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}
	
	//endregion
	
	
	
	//=======//
	// event //
	//=======//
	//region
	
	private static class BeforeRenderEvent extends DhApiBeforeRenderEvent
	{
		@NotNull
		private final IImmersivePortalsAccessor immersivePortals;
		
		
		public BeforeRenderEvent(@NotNull IImmersivePortalsAccessor portalAccessor) { this.immersivePortals = portalAccessor; }
		
		
		@Override
		public void beforeRender(DhApiCancelableEventParam<DhApiRenderParam> event)
		{
			// Actual portal traversal cannot render source LODs; portal destination views
			// render the destination level LODs with the destination camera instead.
			if (this.immersivePortals.isRenderingPortal()
				&& !this.immersivePortals.isRenderingPortalViews())
			{
				event.cancelEvent();
			}
		}
		
	}
	
	//endregion
	
	
	
}
